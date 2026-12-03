/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraftforge.fml.LogicalSide;
import com.google.common.collect.ComparisonChain;
import com.google.common.collect.Lists;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.api.entity.ILaserTrackableFast;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachineTiered;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti;
import micdoodle8.mods.galacticraft.core.client.sounds.GCSounds;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRace;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRaceManager;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlockWithInventory;
import micdoodle8.mods.galacticraft.core.entities.EntityMeteor;
import micdoodle8.mods.galacticraft.core.tile.IMachineSides;
import micdoodle8.mods.galacticraft.core.tile.IMachineSidesProperties;
import micdoodle8.mods.galacticraft.core.tile.IMultiBlock;
import micdoodle8.mods.galacticraft.core.tile.TileEntityMulti;
import micdoodle8.mods.galacticraft.core.util.DamageSourceGC;
import micdoodle8.mods.galacticraft.core.util.RedstoneUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.venus.VenusBlocks;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockLaserTurret;
import micdoodle8.mods.miccore.Annotations.NetworkedField;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import micdoodle8.mods.galacticraft.core.network.GalacticraftPacketBuffer;

public class TileEntityLaserTurret extends TileBaseElectricBlockWithInventory implements IMultiBlock, WorldlyContainer, IMachineSides
{

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        this.onDestroy(this);
        super.preRemoveSideEffects(pos, state);
    }


    private final float RANGE = 15.0F;
    private final float METEOR_RANGE = 90.0F;
    private List<Entity> tracked = Lists.newArrayList();
    private List<String> players = Lists.newArrayList(); // Can be whitelist or
                                                         // blacklist
    private List<Identifier> entities = Lists.newArrayList(); // Can be
                                                                    // whitelist
                                                                    // or
                                                                    // blacklist
    private boolean initialisedMulti = false;
    private AABB renderAABB;

    @NetworkedField(targetSide = LogicalSide.CLIENT) public boolean active = false;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int targettedEntity = -1;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int chargeLevel = 0;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public boolean blacklistMode = false;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public boolean targetMeteors = true;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public boolean alwaysIgnoreSpaceRace = true;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int priorityClosest = 1;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int priorityLowestHealth = 2;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int priorityHighestHealth = 3;

    private UUID ownerUUID = null;
    private String ownerName = null;
    private SpaceRace ownerSpaceRace = null;

    public float pitch;
    public float yaw;
    public float targetPitch;
    public float targetYaw;
    public int timeSinceShot = -1; // Cannot initialise client-only fields
                                   // (causes a server crash on constructing the
                                   // object)

    public TileEntityLaserTurret(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.LASER_TURRET.get(), pos, state, "tile.laser_turret.name");
        inventory = NonNullList.withSize(1, ItemStack.EMPTY);
    }

    @Override
    public void clearRemoved()
    {
        super.clearRemoved();

        this.setOwnerUUID(this.ownerUUID);
    }

    public void setOwnerSpaceRace(SpaceRace spaceRace)
    {
        this.ownerSpaceRace = spaceRace;
    }

    @Override
    public void addExtraNetworkedData(List<Object> networkedList)
    {
        if (!this.getLevel().isClientSide())
        {
            networkedList.add(players.size());
            networkedList.addAll(players);
            networkedList.add(entities.size());
            for (Identifier res : entities)
            {
                networkedList.add(res.toString());
            }
            networkedList.add(ownerUUID != null);
            if (ownerUUID != null)
            {
                networkedList.add(ownerUUID.getMostSignificantBits());
                networkedList.add(ownerUUID.getLeastSignificantBits());
            }
        }
    }

    @Override
    public void readExtraNetworkedData(ByteBuf dataStream)
    {
        if (this.getLevel().isClientSide())
        {
            players.clear();
            int playerSize = dataStream.readInt();
            for (int i = 0; i < playerSize; ++i)
            {
                players.add(GalacticraftPacketBuffer.readString(dataStream));
            }
            entities.clear();
            int entitySize = dataStream.readInt();
            for (int i = 0; i < entitySize; ++i)
            {
                entities.add(Identifier.parse(GalacticraftPacketBuffer.readString(dataStream)));
            }
            if (dataStream.readBoolean())
            {
                ownerUUID = new UUID(dataStream.readLong(), dataStream.readLong());
            }
        }
    }

    public void addPlayer(String player)
    {
        players.add(player);
    }

    public void addEntity(Identifier entity)
    {
        entities.add(entity);
    }

    public void removePlayer(String player)
    {
        for (int i = 0; i < players.size(); ++i)
        {
            if (players.get(i).equals(player))
            {
                players.remove(i--);
            }
        }
    }

    public void removeEntity(Identifier entity)
    {
        for (int i = 0; i < entities.size(); ++i)
        {
            if (entities.get(i).equals(entity))
            {
                entities.remove(i--);
            }
        }
    }

    public List<String> getPlayers()
    {
        return players;
    }

    public List<Identifier> getEntities()
    {
        return entities;
    }

    @Override
    public double getPacketRange()
    {
        return 25.0D;
    }

    public void trackEntity(Entity entity)
    {
        if (!tracked.contains(entity))
            tracked.add(entity);
    }

    private Entity updateTarget()
    {
        List<EntityEntrySortable> list = Lists.newArrayList();
        if (storage.getEnergyStoredGC() > 1000 && !this.getDisabled(0) && !RedstoneUtil.isBlockReceivingRedstone(this.getLevel(), this.getBlockPos()))
        {
            for (int i = 0; i < tracked.size(); ++i)
            {
                Entity e = tracked.get(i);
                if (e.isRemoved())
                {
                    tracked.remove(i--);
                } else
                {
                    boolean shouldTarget = !this.blacklistMode;
                    if (e instanceof Player)
                    {
                        Player toTargetPlayer = (Player) e;
                        if (this.alwaysIgnoreSpaceRace
                            && (toTargetPlayer.getUUID().equals(this.ownerUUID) || this.ownerSpaceRace != null && this.ownerSpaceRace.getPlayerNames().contains(toTargetPlayer.getName().getString())))
                        {
                            shouldTarget = false;
                        } else
                        {
                            for (String player : players)
                            {
                                if (player.equalsIgnoreCase(e.getName().getString()))
                                {
                                    shouldTarget = !shouldTarget;
                                }
                            }
                        }
                    } else if (e instanceof TamableAnimal && ((TamableAnimal) e).getOwnerReference() != null)
                    {
                        if ((((TamableAnimal) e).getOwnerReference().getUUID().equals(this.ownerUUID)) || (this.alwaysIgnoreSpaceRace && this.ownerSpaceRace != null && ((TamableAnimal) e).getOwner() != null
                            && this.ownerSpaceRace.getPlayerNames().contains(((TamableAnimal) e).getOwner().getName().getString())))
                        {
                            shouldTarget = false;
                        }
                    } else
                    {
                        Identifier location = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
                        if (location != null)
                        {
                            for (Identifier entity : entities)
                            {
                                if (location.equals(entity))
                                {
                                    shouldTarget = !shouldTarget;
                                }
                            }
                        }
                    }
                    if (shouldTarget)
                    {
                        Vector3 vec = new Vector3(e.getX(), e.getY() + e.getEyeHeight(), e.getZ());
                        vec.translate(new Vector3(-(this.getBlockPos().getX() + 0.5F), -(this.getBlockPos().getY() + 1.78F), -(this.getBlockPos().getZ() + 0.5F)));
                        Vector3 vecNoHeight = vec.clone();
                        vecNoHeight.y = 0;
                        // Make sure target is within range and not directly
                        // below turret:
                        if ((vec.getMagnitudeSquared() < RANGE * RANGE || (targetMeteors && e instanceof EntityMeteor && vecNoHeight.getMagnitudeSquared() < METEOR_RANGE * METEOR_RANGE))
                            && Math.asin(vec.clone().normalize().y) > -Math.PI / 3.0)
                        {
                            if (e instanceof LivingEntity)
                            {
                                list.add(new EntityEntrySortable((LivingEntity) e, vec.getMagnitude()));
                            } else if (targetMeteors && e instanceof EntityMeteor)
                            {
                                return e;
                            }
                        }
                    }
                }
            }
        }

        list.sort((o1, o2) ->
        {
            if (priorityClosest < priorityHighestHealth && priorityClosest < priorityLowestHealth)
            {
                if (priorityLowestHealth < priorityHighestHealth)
                {
                    return ComparisonChain.start().compare(o1.distance, o2.distance).compare(o1.entity.getHealth(), o2.entity.getHealth()).result();
                } else
                {
                    return ComparisonChain.start().compare(o1.distance, o2.distance).compare(o2.entity.getHealth(), o1.entity.getHealth()).result();
                }
            } else if (priorityHighestHealth < priorityLowestHealth && priorityHighestHealth < priorityClosest)
            {
                return ComparisonChain.start().compare(o2.entity.getHealth(), o1.entity.getHealth()).compare(o1.distance, o2.distance).result();
            } else if (priorityLowestHealth < priorityHighestHealth && priorityLowestHealth < priorityClosest)
            {
                return ComparisonChain.start().compare(o1.entity.getHealth(), o2.entity.getHealth()).compare(o1.distance, o2.distance).result();
            }
            return 0;
        });

        for (EntityEntrySortable entry : list)
        {
            Entity entity = entry.entity;
            Vec3 start = new Vec3(this.getBlockPos().getX() + 0.5F, this.getBlockPos().getY() + 1.78F, this.getBlockPos().getZ() + 0.5F);
            Vec3 end = new Vec3(entity.getX(), entity.getY() + entity.getEyeHeight(), entity.getZ());
            start = start.add(end.add(start.scale(-1)).normalize()); // Start at
                                                                     // block in
                                                                     // front of
                                                                     // laser
                                                                     // facing
                                                                     // direction

            BlockHitResult res = this.getLevel().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
            if (res.getType() != HitResult.Type.BLOCK)
            {
                return entity;
            }
        }

        return null;
    }

    @Override
    public void update()
    {
        super.update();

        if (!this.initialisedMulti)
        {
            this.initialisedMulti = this.initialiseMultiTiles(this.getBlockPos(), this.getLevel());
        }

        Level world = this.getLevel();
        if (world instanceof ServerLevel serverLevel)
        {
            if (storage.getEnergyStoredGC() > 1000 && !this.getDisabled(0) && !RedstoneUtil.isBlockReceivingRedstone(this.getLevel(), this.getBlockPos()))
            {
                if (chargeLevel < 60)
                {
                    chargeLevel++;
                }
            } else
            {
                this.chargeLevel = 0;
            }

            if (ticks % 20 == 0)
            {
                if (storage.getEnergyStoredGC() > 1000 && !this.getDisabled(0) && !RedstoneUtil.isBlockReceivingRedstone(this.getLevel(), this.getBlockPos()))
                {
                    for (Entity e : serverLevel.getAllEntities())
                    {
                        if (e instanceof LivingEntity || e instanceof ILaserTrackableFast)
                        {
                            this.trackEntity(e);
                        }
                    }
                } else
                {
                    this.tracked.clear();
                }

                Entity toTarget = updateTarget();

                if (toTarget != null && this.chargeLevel > 0)
                {
                    active = true;
                    targettedEntity = toTarget.getId();
                } else
                {
                    active = false;
                    targettedEntity = -1;
                }
            }

            if (chargeLevel >= 60 && targettedEntity != -1)
            {
                Entity toTarget = this.getLevel().getEntity(this.targettedEntity);
                if (toTarget != null)
                {
                    if (toTarget instanceof LivingEntity)
                    {
                        LivingEntity entityLiving = (LivingEntity) toTarget;
                        entityLiving.hurt(DamageSourceGC.source(entityLiving.level(), DamageSourceGC.LASER_TURRET), 1.5F);
                    } else if (toTarget instanceof EntityMeteor)
                    {
                        toTarget.discard();
                    }
                    this.getLevel().playSound(null, getBlockPos().above(), GCSounds.laserShoot, SoundSource.BLOCKS, 1.0F, 1.0F);
                    storage.setEnergyStored(storage.getEnergyStoredGC() - 1000);
                    chargeLevel = 0;
                }
            } else if (chargeLevel == 22)
            {
                this.getLevel().playSound(null, getBlockPos().above(), GCSounds.laserCharge, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
        } else
        {
            // Client side only
            if (chargeLevel > 0 && chargeLevel < 60)
            {
                chargeLevel++;
            }

            if (chargeLevel < 5)
            {
                timeSinceShot = 0;
            }

            timeSinceShot++;

            if (active && targettedEntity != -1)
            {
                Entity entity = world.getEntity(targettedEntity);
                if (entity != null && !entity.isRemoved())
                {
                    Vector3 vec = new Vector3(entity.getX(), entity.getY() + entity.getEyeHeight(), entity.getZ());
                    vec.translate(new Vector3(-(this.getBlockPos().getX() + 0.5F), -(this.getBlockPos().getY() + 1.78F), -(this.getBlockPos().getZ() + 0.5F))).normalize();
                    targetPitch = (float) (Math.asin(vec.y) * (180.0F / Math.PI));
                    targetYaw = (float) (Math.atan2(vec.x, vec.z) * (180.0F / Math.PI)) + 90.0F;

                    while (targetYaw > 360.0F)
                    {
                        targetYaw -= 360.0F;
                    }

                    while (targetYaw < 0.0F)
                    {
                        targetYaw += 360.0F;
                    }

                    if (targetPitch > 90.0F)
                    {
                        targetPitch = 90.0F;
                    } else if (targetPitch < -60.0F)
                    {
                        targetPitch = -60.0F;
                    }
                }
            } else
            {
                targetPitch = -45.0F;
            }

            float diffY = targetYaw - yaw;
            if (targetYaw > 270.0F && yaw < 90.0F)
            {
                yaw = yaw + (targetYaw - (yaw + 360.0F)) / 3.0F;
            } else if (targetYaw < 90.0F && yaw > 270.0F)
            {
                yaw = yaw + ((targetYaw + 360.0F) - yaw) / 3.0F;
            } else
            {
                yaw = yaw + diffY / 10.0F;
            }

            float diffP = targetPitch - pitch;
            pitch += diffP / 3.0F;

            while (yaw > 360.0F)
            {
                yaw -= 360.0F;
            }

            while (yaw < 0.0F)
            {
                yaw += 360.0F;
            }

            if (pitch > 90.0F)
            {
                pitch = 90.0F;
            } else if (pitch < -60.0F)
            {
                pitch = -60.0F;
            }
        }
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.readMachineSidesFromNBT(nbt); // Needed by IMachineSides

        ListTag playersTag = nbt.read("PlayerList", ExtraCodecs.NBT).filter(ListTag.class::isInstance).map(ListTag.class::cast).orElseGet(ListTag::new);
        for (int i = 0; i < playersTag.size(); i++)
        {
            CompoundTag tagAt = playersTag.getCompoundOrEmpty(i);
            this.players.add(tagAt.getStringOr("PlayerName", ""));
        }

        ListTag entitiesTag = nbt.read("EntitiesList", ExtraCodecs.NBT).filter(ListTag.class::isInstance).map(ListTag.class::cast).orElseGet(ListTag::new);
        for (int i = 0; i < entitiesTag.size(); i++)
        {
            CompoundTag tagAt = entitiesTag.getCompoundOrEmpty(i);
            this.entities.add(Identifier.parse(tagAt.getStringOr("EntityRes", "")));
        }

        this.active = nbt.getBooleanOr("active", false);
        this.targettedEntity = nbt.getIntOr("targettedEntity", 0);
        this.chargeLevel = nbt.getIntOr("chargeLevel", 0);
        this.blacklistMode = nbt.getBooleanOr("blacklistMode", false);
        this.targetMeteors = nbt.getBooleanOr("targetMeteors", false);
        this.alwaysIgnoreSpaceRace = nbt.getBooleanOr("alwaysIgnoreSpaceRace", false);
        this.priorityClosest = nbt.getIntOr("priorityClosest", 0);
        this.priorityLowestHealth = nbt.getIntOr("priorityLowestHealth", 0);
        this.priorityHighestHealth = nbt.getIntOr("priorityHighestHealth", 0);

        this.ownerName = nbt.read("ownerName", ExtraCodecs.NBT).isPresent() ? nbt.getStringOr("ownerName", "") : null;
        this.ownerUUID = new UUID(nbt.getLongOr("ownerUUIDMost", 0L), nbt.getLongOr("ownerUUIDLeast", 0L));
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        this.addMachineSidesToNBT(nbt); // Needed by IMachineSides

        ListTag playersTag = new ListTag();
        for (String player : this.players)
        {
            CompoundTag tagComp = new CompoundTag();
            tagComp.putString("PlayerName", player);
            playersTag.add(tagComp);
        }

        nbt.store("PlayerList", ExtraCodecs.NBT, playersTag);

        ListTag entitiesTag = new ListTag();
        for (Identifier entity : this.entities)
        {
            CompoundTag tagComp = new CompoundTag();
            tagComp.putString("EntityRes", entity.toString());
            entitiesTag.add(tagComp);
        }

        nbt.store("EntitiesList", ExtraCodecs.NBT, entitiesTag);

        nbt.putBoolean("active", this.active);
        nbt.putInt("targettedEntity", this.targettedEntity);
        nbt.putInt("chargeLevel", this.chargeLevel);
        nbt.putBoolean("blacklistMode", this.blacklistMode);
        nbt.putBoolean("targetMeteors", this.targetMeteors);
        nbt.putBoolean("alwaysIgnoreSpaceRace", this.alwaysIgnoreSpaceRace);
        nbt.putInt("priorityClosest", this.priorityClosest);
        nbt.putInt("priorityLowestHealth", this.priorityLowestHealth);
        nbt.putInt("priorityHighestHealth", this.priorityHighestHealth);

        if (this.ownerName != null)
        {
            nbt.putString("ownerName", this.ownerName);
        }
        if (this.ownerUUID != null)
        {
            nbt.putLong("ownerUUIDMost", this.ownerUUID.getMostSignificantBits());
            nbt.putLong("ownerUUIDLeast", this.ownerUUID.getLeastSignificantBits());
        }

    }

    @Override
    public AABB getRenderBoundingBox()
    {
        if (this.renderAABB == null)
        {
            this.renderAABB = new AABB(getBlockPos().getX(), getBlockPos().getY(), getBlockPos().getZ(), getBlockPos().getX() + 1, getBlockPos().getY() + 2, getBlockPos().getZ() + 1);
        }
        return this.renderAABB;
    }

    public double getMaxRenderDistanceSquared()
    {
        return Constants.RENDERDISTANCE_LONG;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slotID, ItemStack par2ItemStack, Direction par3)
    {
        return this.canPlaceItem(slotID, par2ItemStack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        return slotID == 0;
    }

    @Override
    public boolean canPlaceItem(int slotID, ItemStack itemstack)
    {
        return slotID == 0 && ItemElectricBase.isElectricItem(itemstack);
    }

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[]
        {0};
    }

    @Override
    public boolean hasCustomName()
    {
        return false;
    }

    @Override
    public boolean shouldUseEnergy()
    {
        return false;
    }

    @Override
    public Direction byIndex()
    {
        BlockState state = this.getBlockState();
        if (state.getBlock() instanceof BlockLaserTurret)
        {
            return state.getValue(BlockLaserTurret.FACING);
        }
        return Direction.NORTH;
    }

    @Override
    public Direction getElectricInputDirection()
    {
        switch (this.getSide(MachineSide.ELECTRIC_IN))
        {
            case RIGHT:
                return byIndex().getCounterClockWise();
            case REAR:
                return byIndex().getOpposite();
            case TOP:
                return Direction.UP;
            case BOTTOM:
                return Direction.DOWN;
            case LEFT:
            default:
                return byIndex().getClockWise();
        }
    }

    public void setOwnerUUID(UUID uniqueID)
    {
        this.ownerUUID = uniqueID;
        if (uniqueID != null)
        {
            Player player = this.getLevel().getPlayerByUUID(uniqueID);
            if (player != null)
            {
                this.ownerName = player.getName().getString();
            }
        }
        for (SpaceRace race : SpaceRaceManager.getSpaceRaces())
        {
            if (this.ownerName != null && race.getPlayerNames().contains(this.ownerName))
            {
                this.setOwnerSpaceRace(race);
            }
        }
    }

    public UUID getOwnerUUID()
    {
        return this.ownerUUID;
    }

    @Override
    public boolean onActivated(Player entityPlayer)
    {
        if (entityPlayer instanceof ServerPlayer player)
        {
            GCMachineMenus.openLaserTurret(player, this);
        }
        return true;
    }

    @Override
    public void onCreate(Level world, BlockPos placedPosition)
    {
        List<BlockPos> positions = new LinkedList<>();
        this.getPositions(placedPosition, positions);
        ((BlockMulti) GCBlocks.fakeBlock).makeFakeBlock(world, positions, placedPosition, this.getMultiType());
    }

    @Override
    public void onDestroy(BlockEntity callingBlock)
    {
        BlockPos thisBlock = getBlockPos();
        List<BlockPos> positions = new ArrayList<>();
        this.getPositions(thisBlock, positions);

        for (BlockPos pos : positions)
        {
            BlockState stateAt = this.getLevel().getBlockState(pos);

            if (stateAt.getBlock() == GCBlocks.fakeBlock)
            {
                BlockMulti.EnumBlockMultiType type = stateAt.getValue(BlockMulti.MULTI_TYPE);
                if (type == BlockMulti.EnumBlockMultiType.LASER_TURRET)
                {
                    if (this.getLevel().isClientSide())
                    {
                        this.getLevel().levelEvent(2001, pos, Block.getId(this.getBlockState()));
                    }

                    this.getLevel().removeBlock(pos, false);
                }
            }
        }

        BlockUtil.destroyIfStillPlaced(this, true);
    }

    @Override
    public void getPositions(BlockPos placedPosition, List<BlockPos> positions)
    {
        int buildHeight = this.getLevel().getMaxY();
        int y = placedPosition.getY() + 1;
        if (y > buildHeight)
        {
            return;
        }
        positions.add(new BlockPos(placedPosition.getX(), y, placedPosition.getZ()));
    }

    @Override
    public BlockMulti.EnumBlockMultiType getMultiType()
    {
        return BlockMulti.EnumBlockMultiType.LASER_TURRET;
    }

    protected boolean initialiseMultiTiles(BlockPos pos, Level world)
    {
        // Client can create its own fake blocks and tiles - no need for
        // networking in 1.8+
        if (world.isClientSide())
            this.onCreate(world, pos);

        List<BlockPos> positions = new ArrayList<>();
        this.getPositions(pos, positions);
        boolean result = true;
        for (BlockPos vecToAdd : positions)
        {
            BlockEntity tile = world.getBlockEntity(vecToAdd);
            if (tile instanceof TileEntityMulti)
            {
                ((TileEntityMulti) tile).mainBlockPosition = pos;
            } else
            {
                result = false;
            }
        }
        return result;
    }

    // ------------------
    // Added these methods and field to implement IMachineSides properly
    // ------------------
    @Override
    public MachineSide[] listConfigurableSides()
    {
        return new MachineSide[]
        {MachineSide.ELECTRIC_IN};
    }

    @Override
    public Face[] listDefaultFaces()
    {
        return new Face[]
        {Face.LEFT};
    }

    private MachineSidePack[] machineSides;

    @Override
    public synchronized MachineSidePack[] getAllMachineSides()
    {
        if (machineSides == null)
        {
            this.initialiseSides();
        }

        return machineSides;
    }

    @Override
    public void setupMachineSides(int length)
    {
        machineSides = new MachineSidePack[length];
    }

    @Override
    public void onLoad()
    {
        this.clientOnLoad();
    }

    @Override
    public IMachineSidesProperties getConfigurationType()
    {
        return BlockMachineTiered.MACHINESIDES_RENDERTYPE;
    }
    // ------------------END OF IMachineSides implementation

    private class EntityEntrySortable
    {

        private LivingEntity entity;
        private double distance;

        public EntityEntrySortable(LivingEntity entity, double distance)
        {
            this.entity = entity;
            this.distance = distance;
        }

        public LivingEntity getEntity()
        {
            return entity;
        }

        public void setEntity(LivingEntity entity)
        {
            this.entity = entity;
        }

        public double getDistance()
        {
            return distance;
        }

        public void setDistance(double distance)
        {
            this.distance = distance;
        }
    }
    
    @Override
    @Deprecated
    @ForRemoval(deadline = "4.1.0")
    @ReplaceWith("byIndex()")
    public Direction getFront()
    {
        return this.byIndex();
    }
}
