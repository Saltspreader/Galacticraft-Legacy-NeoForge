/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.api.distmarker.Dist;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.block.entity.BlockEntity;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.OnlyIn;

import micdoodle8.mods.galacticraft.api.tile.ITileClientUpdates;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockBreathableAir;
import micdoodle8.mods.galacticraft.core.blocks.BlockBrightBreathableAir;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.network.IPacketReceiver;
import micdoodle8.mods.galacticraft.core.network.PacketDynamic;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.RedstoneUtil;

import io.netty.buffer.ByteBuf;

//ITileClientUpdates for changing in facing;  IPacketReceiver for initial transfer of NBT Data (airToRestore)
public class TileEntityArclamp extends BlockEntity implements ITileClientUpdates, IPacketReceiver
{

    private static final int LIGHTRANGE = 14;
    private int ticks = 0;
    private int sideRear = 0;
    public int facing = 0;
    private HashSet<BlockVec3> airToRestore = new HashSet<>();
    private intBucket[] buckets;
    private static intBucket[] bucketsServer;
    private static AtomicBoolean usingBucketsServer = new AtomicBoolean();
    private AtomicBoolean usingBuckets;
    private boolean isActive = false;
    private AABB thisAABB;
    private Vec3 thisPos;
    private int facingSide = 0;

    static
    {
        bucketsServer = new intBucket[256];
        checkedInit(bucketsServer);
    }

    public TileEntityArclamp(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.ARCLAMP.get(), pos, state);
    }

    public void update()
    {
        boolean initialLight = false;

        if (RedstoneUtil.isBlockReceivingRedstone(this.getLevel(), this.getBlockPos()))
        {
            if (this.isActive)
            {
                this.isActive = false;
                this.revertAir();
                this.setChanged();
            }
            else if (!this.airToRestore.isEmpty() && this.ticks % 100 == 0)
            {
                this.revertAir();
            }
        } else if (!this.isActive && this.getBlockPos().getX() >= -30000000 + 32 && this.getBlockPos().getZ() >= -30000000 + 32 && this.getBlockPos().getX() < 30000000 - 32 && this.getBlockPos().getZ() < 30000000 - 32)
        {
            this.isActive = true;
            initialLight = true;
        }

        if (this.isActive)
        {
            // Test for first tick after placement
            if (this.thisAABB == null)
            {
                initialLight = true;
                int side = LegacyBlockMetadata.metadata(this.getBlockState());
                switch (side)
                {
                    case 0:
                        this.sideRear = side; // Down
                        this.facingSide = this.facing + 2;
                        break;
                    case 1:
                        this.sideRear = side; // Up
                        this.facingSide = this.facing + 2;
                        break;
                    case 2:
                        this.sideRear = side; // North
                        this.facingSide = this.facing;
                        if (this.facing > 1)
                        {
                            this.facingSide = 7 - this.facing;
                        }
                        break;
                    case 3:
                        this.sideRear = side; // South
                        this.facingSide = this.facing;
                        if (this.facing > 1)
                        {
                            this.facingSide += 2;
                        }
                        break;
                    case 4:
                        this.sideRear = side; // West
                        this.facingSide = this.facing;
                        break;
                    case 5:
                        this.sideRear = side; // East
                        this.facingSide = this.facing;
                        if (this.facing > 1)
                        {
                            this.facingSide = 5 - this.facing;
                        }
                        break;
                    default:
                }

                this.thisAABB = getAABBforSideAndFacing();
            }

            if (initialLight || this.ticks % 100 == 0)
            {
                this.lightArea();
            }

            if (!this.getLevel().isClientSide() && this.getLevel().getRandom().nextInt(20) == 0)
            {
                List<Entity> moblist = this.getLevel().getEntities((Entity) null, this.thisAABB, entity -> entity instanceof Enemy);

                if (!moblist.isEmpty())
                {
                    Vec3 thisVec3 = new Vec3(this.getBlockPos().getX(), this.getBlockPos().getY(), this.getBlockPos().getZ());
                    for (Entity entry : moblist)
                    {
                        if (!(entry instanceof PathfinderMob))
                        {
                            continue;
                        }
                        PathfinderMob mob = (PathfinderMob) entry;
                        // Check whether the mob can actually *see* the arclamp
                        // tile
                        // if (this.world.func_147447_a(thisPos, new
                        // Vec3(entry.posX, entry.posY, entry.posZ), true, true,
                        // false) != null) continue;

                        PathNavigation nav = mob.getNavigation();
                        if (nav == null)
                        {
                            continue;
                        }

                        Vec3 vecNewTarget = DefaultRandomPos.getPosAway(mob, 28, 11, this.thisPos);
                        if (vecNewTarget == null)
                        {
                            continue;
                        }

                        double distanceNew = vecNewTarget.distanceToSqr(thisVec3);
                        double distanceCurrent = thisVec3.distanceToSqr(mob.position());
                        if (distanceNew > distanceCurrent)
                        {
                            Vec3 vecOldTarget = null;
                            if (nav.getPath() != null && !nav.getPath().isDone())
                            {
                                vecOldTarget = nav.getPath().getNextEntityPos(mob);
                            }
                            if (vecOldTarget == null || distanceCurrent > vecOldTarget.distanceToSqr(thisVec3))
                            {
                                nav.moveTo(vecNewTarget.x, vecNewTarget.y, vecNewTarget.z, 1.3D);
                            }
                        }
                    }
                }
            }
        }

        this.ticks++;
    }

    private AABB getAABBforSideAndFacing()
    {
        int x = this.getBlockPos().getX();
        int y = this.getBlockPos().getY();
        int z = this.getBlockPos().getZ();
        int rangeForSide[] = new int[6];
        for (int i = 0; i < 6; i++)
        {
            rangeForSide[i] = (i == this.sideRear) ? 2 : (i == (this.facingSide ^ 1)) ? 4 : 25;
        }
        return new AABB(x - rangeForSide[4], y - rangeForSide[0], z - rangeForSide[2], x + rangeForSide[5], y + rangeForSide[1], z + rangeForSide[3]);
    }

    @Override
    public void onLoad()
    {
        this.thisPos = new Vec3(this.getBlockPos().getX() + 0.5D, this.getBlockPos().getY() + 0.5D, this.getBlockPos().getZ() + 0.5D);
        this.ticks = 0;
        this.thisAABB = null;
        if (this.getLevel().isClientSide())
        {
            this.clientOnLoad();
            GalacticraftCore.packetPipeline.sendToServer(new PacketDynamic(this));
        }
        else
        {
            this.buckets = bucketsServer;
            this.usingBuckets = usingBucketsServer;
            BlockPos pos = this.getBlockPos();
            this.isActive = pos.getX() >= -29999968 && pos.getZ() >= -29999968
                && pos.getX() < 29999968 && pos.getZ() < 29999968;
        }
    }

    @Override
    public void setRemoved()
    {
        this.revertAir();
        this.isActive = false;
        super.setRemoved();
    }

    public void lightArea()
    {
        if (this.getLevel() == null || this.getLevel().isClientSide() || this.usingBuckets == null || this.usingBuckets.getAndSet(true))
        {
            return;
        }
        try
        {
            Block air = Blocks.AIR;
            Block breatheableAirID = GCBlocks.breatheableAir;
            BlockState brightAir = GCBlocks.brightAir.defaultBlockState();
            BlockState brightBreatheableAir = GCBlocks.brightBreatheableAir.defaultBlockState();
            boolean dirty = false;
            checkedClear();
            HashSet<BlockVec3> airToRevert = new HashSet<>();
            airToRevert.addAll(airToRestore);
            LinkedList<BlockVec3> airNew = new LinkedList<>();
            LinkedList<BlockVec3> currentLayer = new LinkedList<>();
            LinkedList<BlockVec3> nextLayer = new LinkedList<>();
            BlockVec3 thisvec = new BlockVec3(this);
            currentLayer.add(thisvec);
            Level world = this.getLevel();
            int sideskip1 = this.sideRear;
            int sideskip2 = this.facingSide ^ 1;
            int side, bits;
            for (int i = 0; i < 6; i++)
            {
                if (i != sideskip1 && i != sideskip2 && i != (sideskip1 ^ 1) && i != (sideskip2 ^ 1))
                {
                    BlockVec3 onEitherSide = thisvec.newVecSide(i);
                    BlockState state = onEitherSide.getBlockStateSafe_noChunkLoad(world);
                    if (state != null && state.getLightDampening() < 15)
                    {
                        currentLayer.add(onEitherSide);
                    }
                }
            }
            BlockVec3 inFront = new BlockVec3(this);
            for (int i = 0; i < 4; i++)
            {
                inFront = inFront.newVecSide(this.facingSide);
                BlockState state = inFront.getBlockStateSafe_noChunkLoad(world);
                if (state != null && state.getLightDampening() == 15)
                {
                    break;
                }
                inFront = inFront.newVecSide(sideskip1 ^ 1);
                state = inFront.getBlockStateSafe_noChunkLoad(world);
                if (state != null && state.getLightDampening() < 15)
                {
                    currentLayer.add(inFront);
                } else
                {
                    break;
                }
            }

            inFront = new BlockVec3(this).newVecSide(this.facingSide);

            for (int count = 0; count < LIGHTRANGE; count++)
            {
                for (BlockVec3 vec : currentLayer)
                {
                    // Shape the arc lamp lighted area to more of a cone in front of
                    // it
                    if (count > 1)
                    {
                        int offset = 0;
                        switch (this.facingSide)
                        {
                            case 0:
                                offset = inFront.y - vec.y;
                                break;
                            case 1:
                                offset = vec.y - inFront.y;
                                break;
                            case 2:
                                offset = inFront.z - vec.z;
                                break;
                            case 3:
                                offset = vec.z - inFront.z;
                                break;
                            case 4:
                                offset = inFront.x - vec.x;
                                break;
                            case 5:
                                offset = vec.x - inFront.x;
                                break;
                        }
                        int offset2 = 0;
                        switch (this.sideRear ^ 1)
                        {
                            case 0:
                                offset2 = inFront.y - vec.y;
                                break;
                            case 1:
                                offset2 = vec.y - inFront.y;
                                break;
                            case 2:
                                offset2 = inFront.z - vec.z;
                                break;
                            case 3:
                                offset2 = vec.z - inFront.z;
                                break;
                            case 4:
                                offset2 = inFront.x - vec.x;
                                break;
                            case 5:
                                offset2 = vec.x - inFront.x;
                                break;
                        }
                        if (offset2 - 2 > offset)
                            offset = offset2 - 2;
                        if (Math.abs(vec.x - inFront.x) > offset + 2)
                            continue;
                        if (Math.abs(vec.y - inFront.y) > offset + 2)
                            continue;
                        if (Math.abs(vec.z - inFront.z) > offset + 2)
                            continue;
                    }

                    // Now process each layer outwards from the source, finding new
                    // blocks to light (similar to ThreadFindSeal)
                    // This is high performance code using our own custom HashSet
                    // (that's intBucket)
                    side = 0;
                    bits = vec.sideDoneBits;
                    boolean doShine = false;
                    do
                    {
                        // Skip the side which this was entered from
                        // and never go 'backwards'
                        if ((bits & (1 << side)) == 0)
                        {
                            BlockVec3 sideVec = vec.newVecSide(side);
                            boolean toAdd = false;
                            if (!checkedContains(vec, side))
                            {
                                checkedAdd(sideVec);
                                toAdd = true;
                            }

                            BlockState bs = sideVec.getBlockStateSafe_noChunkLoad(world);
                            if (bs == null)
                            {
                                side++;
                                continue;
                            }
                            Block b = bs.getBlock();
                            if (b instanceof AirBlock)
                            {
                                if (toAdd && side != sideskip1 && side != sideskip2)
                                {
                                    nextLayer.add(sideVec);
                                }
                            } else
                            {
                                doShine = true;
                                // Glass blocks go through to the next layer as well
                                if (side != sideskip1 && side != sideskip2)
                                {
                                    if (toAdd && b != null && bs.getLightDampening() == 0)
                                    {
                                        nextLayer.add(sideVec);
                                    }
                                }
                            }
                        }
                        side++;
                    } while (side < 6);

                    if (doShine)
                    {
                        airNew.add(vec);
                        BlockState current = vec.getBlockStateSafe_noChunkLoad(world);
                        if (current != null && current.is(Blocks.AIR))
                        {
                            dirty |= this.brightenAir(world, vec, brightAir);
                        }
                        else if (current != null && current.is(breatheableAirID))
                        {
                            dirty |= this.brightenAir(world, vec, brightBreatheableAir.setValue(
                                BlockBrightBreathableAir.THERMAL, current.getValue(BlockBreathableAir.THERMAL)));
                        }
                    }
                }
                if (nextLayer.size() == 0)
                {
                    break;
                }
                currentLayer = nextLayer;
                nextLayer = new LinkedList<BlockVec3>();
            }

            // Restore air in the old beam that the new beam no longer reaches.
            airToRevert.removeAll(airNew);
            for (BlockVec3 vec : airToRevert)
            {
                if (this.setDarkerAir(world, vec))
                {
                    this.airToRestore.remove(vec);
                    dirty = true;
                }
            }

            if (dirty)
            {
                this.setChanged();
            }
        }
        finally
        {
            this.usingBuckets.set(false);
        }
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);

        this.facing = nbt.getIntOr("Facing", 0);
        if (GCCoreUtil.getEffectiveSide() == LogicalSide.SERVER)
        {
            this.airToRestore.clear();
            ListTag airBlocks = nbt.read("AirBlocks", ExtraCodecs.NBT).filter(ListTag.class::isInstance).map(ListTag.class::cast).orElseGet(ListTag::new);
            if (airBlocks.size() > 0)
            {
                for (int j = airBlocks.size() - 1; j >= 0; j--)
                {
                    CompoundTag tag1 = airBlocks.getCompoundOrEmpty(j);
                    if (tag1 != null)
                    {
                        this.airToRestore.add(BlockVec3.readFromNBT(tag1));
                    }
                }
            }
        }
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);

        nbt.putInt("Facing", this.facing);

        ListTag airBlocks = new ListTag();

        for (BlockVec3 vec : this.airToRestore)
        {
            CompoundTag tag = new CompoundTag();
            vec.writeToNBT(tag);
            airBlocks.add(tag);
        }
        nbt.store("AirBlocks", ExtraCodecs.NBT, airBlocks);
    }

    public void facingChanged()
    {
        this.facing -= 2;
        if (this.facing < 0)
        {
            this.facing = 1 - this.facing;
            // facing sequence: 0 - 3 - 1 - 2
        }

        this.updateAllInDimension();
        this.thisAABB = null;
        this.revertAir();
        this.setChanged();
        this.ticks = 91;
    }

    private static final int AIR_UPDATE_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_ON_PLACE;

    private boolean brightenAir(Level level, BlockVec3 vec, BlockState state)
    {
        if (level.setBlock(vec.toBlockPos(), state, AIR_UPDATE_FLAGS))
        {
            this.airToRestore.add(vec);
            return true;
        }
        return false;
    }

    private boolean setDarkerAir(Level level, BlockVec3 vec)
    {
        BlockPos pos = vec.toBlockPos();
        if (!level.hasChunkAt(pos))
        {
            return false;
        }

        BlockState state = level.getBlockState(pos);
        if (state.is(GCBlocks.brightAir))
        {
            return level.setBlock(pos, Blocks.AIR.defaultBlockState(), AIR_UPDATE_FLAGS);
        }
        if (state.is(GCBlocks.brightBreatheableAir))
        {
            BlockState breathable = GCBlocks.breatheableAir.defaultBlockState().setValue(
                BlockBreathableAir.THERMAL, state.getValue(BlockBrightBreathableAir.THERMAL));
            return level.setBlock(pos, breathable, AIR_UPDATE_FLAGS);
        }
        return true;
    }

    private void revertAir()
    {
        Level level = this.getLevel();
        if (level != null && !level.isClientSide() && this.airToRestore.removeIf(vec -> this.setDarkerAir(level, vec)))
        {
            this.setChanged();
        }
    }

    public boolean getEnabled()
    {
        return !RedstoneUtil.isBlockReceivingRedstone(this.getLevel(), this.getBlockPos());
    }

    private void checkedAdd(BlockVec3 vec)
    {
        int dx = this.getBlockPos().getX() - vec.x;
        int dz = this.getBlockPos().getZ() - vec.z;
        if (dx < -8191 || dx > 8192)
            return;
        if (dz < -8191 || dz > 8192)
            return;
        intBucket bucket = buckets[((dx & 15) << 4) + (dz & 15)];
        bucket.add(vec.y + ((dx & 0x3FF0) + ((dz & 0x3FF0) << 10) << 4));
    }

    /**
     * Currently unused - the sided implementation is used instead
     */
    private boolean checkedContains(BlockVec3 vec)
    {
        int dx = this.getBlockPos().getX() - vec.x;
        int dz = this.getBlockPos().getZ() - vec.z;
        if (dx < -8191 || dx > 8192)
            return true;
        if (dz < -8191 || dz > 8192)
            return true;
        intBucket bucket = buckets[((dx & 15) << 4) + (dz & 15)];
        return bucket.contains(vec.y + ((dx & 0x3FF0) + ((dz & 0x3FF0) << 10) << 4));
    }

    private boolean checkedContains(BlockVec3 vec, int side)
    {
        int y = vec.y;
        int dx = this.getBlockPos().getX() - vec.x;
        int dz = this.getBlockPos().getZ() - vec.z;
        switch (side)
        {
            case 0:
                y--;
                if (y < 0)
                    return true;
                break;
            case 1:
                y++;
                if (y > 255)
                    return true;
                break;
            case 2:
                dz++;
                break;
            case 3:
                dz--;
                break;
            case 4:
                dx++;
                break;
            case 5:
                dx--;
        }
        if (dx < -8191 || dx > 8192)
            return true;
        if (dz < -8191 || dz > 8192)
            return true;
        intBucket bucket = buckets[((dx & 15) << 4) + (dz & 15)];
        return bucket.contains(y + ((dx & 0x3FF0) + ((dz & 0x3FF0) << 10) << 4));
    }

    private static void checkedInit(intBucket[] buckets)
    {
        for (int i = 0; i < 256; i++)
        {
            buckets[i] = new intBucket();
        }
    }

    private void checkedClear()
    {
        for (int i = 0; i < 256; i++)
        {
            this.buckets[i].clear();
        }
    }

    public static class intBucket
    {

        private int maxSize = 12; // default size
        private int size = 0;
        private int[] table = new int[maxSize];

        public void add(int i)
        {
            if (this.contains(i))
                return;

            if (size >= maxSize)
            {
                int[] newTable = new int[maxSize + maxSize];
                System.arraycopy(table, 0, newTable, 0, maxSize);
                table = newTable;
                maxSize += maxSize;
            }
            table[size] = i;
            size++;
        }

        public boolean contains(int test)
        {
            for (int i = size - 1; i >= 0; i--)
            {
                if (table[i] == test)
                    return true;
            }
            return false;
        }

        public void clear()
        {
            size = 0;
        }

        public int size()
        {
            return size;
        }

        public int[] contents()
        {
            return table;
        }
    }

    @Override
    public void buildDataPacket(int[] data)
    {
        data[0] = this.facing;
    }

    @Override
    public void updateClient(List<Object> data)
    {
        this.facing = (Integer) data.get(1);
        this.revertAir();
        this.thisAABB = null;
        this.ticks = 86;
    }

    @Override
    public void getNetworkedData(ArrayList<Object> sendData)
    {
        for (BlockVec3 vec : this.airToRestore)
        {
            sendData.add(vec);
        }
    }

    @Override
    public void decodePacketdata(ByteBuf buffer)
    {
        while (buffer.readableBytes() >= 12)
        {
            int x = buffer.readInt();
            int y = buffer.readInt();
            int z = buffer.readInt();
            this.airToRestore.add(new BlockVec3(x, y, z));
        }
    }
}
