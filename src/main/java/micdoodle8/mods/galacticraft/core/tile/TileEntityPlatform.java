/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.shapes.CollisionContext;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import net.minecraft.client.Minecraft;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;


import micdoodle8.mods.galacticraft.core.util.SolarEnvironment;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockPlatform;
import micdoodle8.mods.galacticraft.core.blocks.BlockPlatform.EnumCorner;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;

public class TileEntityPlatform extends BlockEntity
{

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        this.onDestroy(this);
        super.preRemoveSideEffects(pos, state);
    }


    private static final int MAXRANGE = 16;
    private int corner = 0;
    private AABB detection = null;
    private boolean noCollide;
    private UUID authorizedRider;
    private long authorizationExpires;
    private BlockPos lowerEndpoint;
    private boolean descending;
    private boolean moving;
    private boolean lightOn = false;
    private int colorState = 0; // 0 = green 1 = red
    private int colorTicks = 0;
    private int lightA;
    private int lightB;
    private int deltaY;
    private boolean firstTickCheck;

    public TileEntityPlatform(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.PLATFORM.get(), pos, state);
        this.corner = state.getValue(BlockPlatform.CORNER).getMeta();
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.corner = nbt.getIntOr("co", this.getBlockState().getValue(BlockPlatform.CORNER).getMeta());
        if (this.corner != 0)
        {
            this.firstTickCheck = true;
        }
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putInt("co", this.corner);
    }

    public void update()
    {
        if (this.firstTickCheck && !this.getLevel().isClientSide())
        {
            this.firstTickCheck = !this.checkIntact();
        }

        if (this.corner == 0 && !this.getLevel().isClientSide())
        {
            final List<TileEntityPlatform> adjacentPlatforms = new LinkedList<>();
            final int thisX = this.getBlockPos().getX();
            final int thisY = this.getBlockPos().getY();
            final int thisZ = this.getBlockPos().getZ();

            for (int x = -1; x < 1; x++)
            {
                for (int z = -1; z < 1; z++)
                {
                    BlockPos pos = new BlockPos(x + thisX, thisY, z + thisZ);
                    final BlockEntity tile = this.getLevel().hasChunkAt(pos) ? this.getLevel().getBlockEntity(pos) : null;

                    if (tile instanceof TileEntityPlatform && !tile.isRemoved() && ((TileEntityPlatform) tile).corner == 0)
                    {
                        final BlockEntity tileUp = this.getLevel().getBlockEntity(pos.above());
                        final BlockEntity tileDown = this.getLevel().getBlockEntity(pos.below());
                        if (!(tileUp instanceof TileEntityPlatform) && !(tileDown instanceof TileEntityPlatform))
                        {
                            adjacentPlatforms.add((TileEntityPlatform) tile);
                        }
                    }
                }
            }

            if (adjacentPlatforms.size() == 4)
            {
                int index = 1;
                for (final TileEntityPlatform tile : adjacentPlatforms)
                {
                    tile.setWhole(index++);
                    ;
                }
            }
        } else if (this.getLevel().isClientSide())
        {
            this.updateClient();
        }
        else if (this.getLevel() instanceof ServerLevel server && this.getBlockState().getValue(BlockPlatform.CORNER) == EnumCorner.NW)
        {
            this.authorizeRiders(server);
        }
    }

    private void authorizeRiders(ServerLevel level)
    {
        if (this.authorizedRider != null && this.authorizationExpires >= level.getGameTime())
        {
            return;
        }

        BlockPos source = this.getBlockPos();
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, this.detectionBounds()))
        {
            if (player.isSpectator() || player.getVehicle() != null || !this.isCompleteAt(source))
            {
                continue;
            }
            double deckHeight = SolarEnvironment.isOrbitLevel(level) ? 1D : BlockPlatform.HEIGHT;
            if (Math.abs(player.getY() - source.getY() - deckHeight) > 0.35D)
            {
                continue;
            }
            var input = player.getLastClientInput();
            int direction = input.shift() ? -1 : input.jump() ? 1 : 0;
            if (direction == 0)
            {
                continue;
            }
            int distance = this.checkNextPlatform(direction, player);
            if (distance > 0 && level.getBlockEntity(source.offset(0, direction * distance, 0)) instanceof TileEntityPlatform destination
                && (destination.authorizedRider == null || destination.authorizationExpires < level.getGameTime()))
            {
                // Only the higher platform intersects the rider's path.
                TileEntityPlatform higher = direction > 0 ? destination : this;
                higher.authorizedRider = player.getUUID();
                higher.authorizationExpires = level.getGameTime() + 180;
                higher.lowerEndpoint = direction > 0 ? source : destination.getBlockPos();
                higher.descending = direction < 0;
                break;
            }
        }
    }

    private AABB detectionBounds()
    {
        if (this.detection == null)
        {
            BlockPos pos = this.getBlockPos();
            this.detection = new AABB(pos.getX() + 0.9D, pos.getY() + 0.75D, pos.getZ() + 0.9D,
                pos.getX() + 1.1D, pos.getY() + 1.85D, pos.getZ() + 1.1D);
        }
        return this.detection;
    }

    public boolean allowsRiderThrough(Entity entity)
    {
        if (this.getLevel().isClientSide() && entity == GalacticraftCore.proxy.getLocalPlayer())
        {
            return this.noCollide;
        }
        if (!(entity instanceof ServerPlayer player) || player.level() != this.getLevel() || player.getVehicle() != null)
        {
            return false;
        }

        BlockPos northwest = switch (this.getBlockState().getValue(BlockPlatform.CORNER))
        {
            case NW -> this.getBlockPos();
            case NE -> this.getBlockPos().west();
            case SW -> this.getBlockPos().north();
            case SE -> this.getBlockPos().west().north();
            default -> null;
        };
        if (northwest == null || !(this.getLevel().getBlockEntity(northwest) instanceof TileEntityPlatform controller)
            || !player.getUUID().equals(controller.authorizedRider) || controller.authorizationExpires < this.getLevel().getGameTime())
        {
            return false;
        }

        double deckHeight = SolarEnvironment.isOrbitLevel(this.getLevel()) ? 1D : BlockPlatform.HEIGHT;
        double upperLimit = northwest.getY() + deckHeight + (controller.descending ? 0.35D : 0D);
        return Math.abs(player.getX() - northwest.getX() - 1D) <= 0.6D
            && Math.abs(player.getZ() - northwest.getZ() - 1D) <= 0.6D
            && player.getY() < upperLimit && player.getY() >= controller.lowerEndpoint.getY() + deckHeight - 0.5D;
    }

    private void updateClient()
    {
        Client.update(this);
    }

    private static class Client
    {
        private static void update(TileEntityPlatform platform)
        {
            platform.lightOn = false;
            if (platform.colorTicks > 0)
            {
                if (--platform.colorTicks == 0)
                {
                    platform.colorState = 0;
                }
            }

            BlockState b = platform.getLevel().getBlockState(platform.getBlockPos());
            if (b.getBlock() == GCBlocks.platform && b.getValue(BlockPlatform.CORNER) == BlockPlatform.EnumCorner.NW)
            {
                // Scan area for player entities and light up
                final List<Player> list = platform.getLevel().getEntitiesOfClass(Player.class, platform.detectionBounds());

                if (list.size() > 0)
                {
                    // Light up the platform
                    platform.lightOn = true;

                    // If this player is within the box
                    LocalPlayer p = Minecraft.getInstance().player;
                    GCPlayerStatsClient stats = p == null ? null : GCPlayerStatsClient.get(p);
                    if (stats != null && list.contains(p) && !stats.getPlatformControlled() && p.getVehicle() == null)
                    {
                        if (p.input.keyPresses.shift())
                        {
                            int canDescend = platform.checkNextPlatform(-1, p);
                            if (canDescend == -1)
                            {
                                platform.colorState = 1;
                                platform.colorTicks = 16;
                            } else if (canDescend > 0)
                            {
                                BlockEntity te = platform.getLevel().getBlockEntity(platform.getBlockPos().below(canDescend));
                                if (te instanceof TileEntityPlatform)
                                {
                                    TileEntityPlatform tep = (TileEntityPlatform) te;
                                    stats.startPlatformAscent(platform, tep, platform.getBlockPos().getY() - canDescend + (SolarEnvironment.isOrbitLevel(platform.getLevel()) ? 0.97D : (double) BlockPlatform.HEIGHT));
                                    platform.startMove(tep);
                                    tep.startMove(platform);
                                }
                            }
                        } else if (p.input.keyPresses.jump())
                        {
                            int canAscend = platform.checkNextPlatform(1, p);
                            if (canAscend == -1)
                            {
                                platform.colorState = 1;
                                platform.colorTicks = 16;
                            } else if (canAscend > 0)
                            {
                                BlockEntity te = platform.getLevel().getBlockEntity(platform.getBlockPos().above(canAscend));
                                if (te instanceof TileEntityPlatform)
                                {
                                    p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, 0D));
                                    TileEntityPlatform tep = (TileEntityPlatform) te;
                                    stats.startPlatformAscent(tep, platform, platform.getBlockPos().getY() + canAscend + BlockPlatform.HEIGHT + 0.01D);
                                    platform.startMove(tep);
                                    tep.startMove(platform);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void startMove(TileEntityPlatform te)
    {
        this.moving = true;
        this.lightA = this.getBlendedLight();
        this.lightB = te.getBlendedLight();
        this.deltaY = te.getBlockPos().getY() - this.getBlockPos().getY();
    }

    /**
     * @return 0 for no platform, range for good platform, -1 for blocked
     *         platform
     */
    private int checkNextPlatform(int direction, Player player)
    {
        BlockPos source = this.getBlockPos();
        for (int distance = 1; distance <= MAXRANGE; distance++)
        {
            BlockPos target = source.offset(0, distance * direction, 0);
            if (target.getY() < this.getLevel().getMinY() || target.getY() > this.getLevel().getMaxY()
                || !this.getLevel().hasChunkAt(target))
            {
                break;
            }

            int nw = this.checkCorner(target, EnumCorner.NW);
            int ne = this.checkCorner(target.east(), EnumCorner.NE);
            int sw = this.checkCorner(target.south(), EnumCorner.SW);
            int se = this.checkCorner(target.south().east(), EnumCorner.SE);
            if (nw >= 2 || ne >= 2 || sw >= 2 || se >= 2)
            {
                return -1;
            }
            if (nw + ne + sw + se == 4)
            {
                return this.motionObstructed(player, target) ? -1 : distance;
            }
        }
        return 0;
    }

    private boolean isCompleteAt(BlockPos pos)
    {
        return this.matchesCorner(pos, EnumCorner.NW) && this.matchesCorner(pos.east(), EnumCorner.NE)
            && this.matchesCorner(pos.south(), EnumCorner.SW) && this.matchesCorner(pos.south().east(), EnumCorner.SE);
    }

    private boolean matchesCorner(BlockPos pos, EnumCorner corner)
    {
        if (!this.getLevel().hasChunkAt(pos))
        {
            return false;
        }
        BlockState state = this.getLevel().getBlockState(pos);
        return state.is(GCBlocks.platform) && state.getValue(BlockPlatform.CORNER) == corner;
    }

    /**
     * @return 0 for air, 1 for good platform, 2 for blocked platform, 3 for
     *         block
     */
    private int checkCorner(BlockPos blockPos, EnumCorner corner)
    {
        if (!this.getLevel().hasChunkAt(blockPos))
        {
            return 3;
        }
        BlockState b = this.getLevel().getBlockState(blockPos);
        if (b.getBlock() instanceof AirBlock)
        {
            return 0;
        }
        if (b.getBlock() == GCBlocks.platform && b.getValue(BlockPlatform.CORNER) == corner)
        {
            return (this.getLevel().getBlockState(blockPos.above()).isSuffocating(this.getLevel(), blockPos.above()) || this.getLevel().getBlockState(blockPos.above(2)).isSuffocating(this.getLevel(), blockPos.above(2))) ? 2 : 1;
        }
        if (b.isSuffocating(this.getLevel(), blockPos) || b.isSolidRender())
        {
            return 3;
        }
        return 0;
    }

    private void setWhole(int index)
    {
        this.corner = index;
        this.setChanged();
        this.getLevel().setBlockAndUpdate(this.getBlockPos(), GCBlocks.platform.defaultBlockState().setValue(BlockPlatform.CORNER, EnumCorner.byMetadata(index)));
    }

    public void onDestroy(BlockEntity callingBlock)
    {
        if (this.corner > 0)
        {
            resetBlocks();
        }
        BlockUtil.destroyIfStillPlaced(this, true);
    }

    private void resetBlocks()
    {
        List<BlockPos> positions = new ArrayList<>();
        this.getPositions(this.getBlockPos(), positions);

        for (BlockPos pos : positions)
        {
            if (this.getLevel().hasChunkAt(pos) && this.getLevel().getBlockState(pos).getBlock() == GCBlocks.platform)
            {
                final BlockEntity tile = this.getLevel().getBlockEntity(pos);
                if (tile instanceof TileEntityPlatform)
                {
                    ((TileEntityPlatform) tile).setWhole(0);
                }
            }
        }
    }

    public void getPositions(BlockPos blockPos, List<BlockPos> positions)
    {
        int x = blockPos.getX();
        int y = blockPos.getY();
        int z = blockPos.getZ();
        switch (this.corner)
        {
            case 0:
                break;
            case 1:
                positions.add(new BlockPos(x + 1, y, z));
                positions.add(new BlockPos(x, y, z + 1));
                positions.add(new BlockPos(x + 1, y, z + 1));
                break;
            case 2:
                positions.add(new BlockPos(x + 1, y, z));
                positions.add(new BlockPos(x, y, z - 1));
                positions.add(new BlockPos(x + 1, y, z - 1));
                break;
            case 3:
                positions.add(new BlockPos(x - 1, y, z));
                positions.add(new BlockPos(x, y, z + 1));
                positions.add(new BlockPos(x - 1, y, z + 1));
                break;
            case 4:
                positions.add(new BlockPos(x - 1, y, z));
                positions.add(new BlockPos(x, y, z - 1));
                positions.add(new BlockPos(x - 1, y, z - 1));
                break;
        }
    }

    private boolean checkIntact()
    {
        BlockState bs = this.getLevel().getBlockState(this.getBlockPos());
        if (bs.getBlock() != GCBlocks.platform || ((BlockPlatform.EnumCorner) bs.getValue(BlockPlatform.CORNER)).getMeta() != this.corner)
        {
            this.resetBlocks();
            return false;
        }
        int x = this.getBlockPos().getX();
        int y = this.getBlockPos().getY();
        int z = this.getBlockPos().getZ();
        int count = 0;
        switch (this.corner)
        {
            case 0:
                count = 3;
                break;
            case 1:
                count += checkState(new BlockPos(x + 1, y, z), 3);
                count += checkState(new BlockPos(x, y, z + 1), 2);
                count += checkState(new BlockPos(x + 1, y, z + 1), 4);
                break;
            case 2:
                count += checkState(new BlockPos(x + 1, y, z), 4);
                count += checkState(new BlockPos(x, y, z - 1), 1);
                count += checkState(new BlockPos(x + 1, y, z - 1), 3);
                break;
            case 3:
                count += checkState(new BlockPos(x - 1, y, z), 1);
                count += checkState(new BlockPos(x, y, z + 1), 4);
                count += checkState(new BlockPos(x - 1, y, z + 1), 2);
                break;
            case 4:
                count += checkState(new BlockPos(x - 1, y, z), 2);
                count += checkState(new BlockPos(x, y, z - 1), 3);
                count += checkState(new BlockPos(x - 1, y, z - 1), 1);
                break;
        }

        if (count >= 3)
        {
            return count == 3;
        }

        this.resetBlocks();
        return true;
    }

    private int checkState(BlockPos blockPos, int meta)
    {
        if (!this.getLevel().hasChunkAt(blockPos))
            return 4;

        BlockState bs = this.getLevel().getBlockState(blockPos);
        if (bs.getBlock() == GCBlocks.platform && ((BlockPlatform.EnumCorner) bs.getValue(BlockPlatform.CORNER)).getMeta() == meta)
        {
            final BlockEntity tile = this.getLevel().getBlockEntity(blockPos);
            if (tile instanceof TileEntityPlatform)
            {
                ((TileEntityPlatform) tile).corner = meta;
                ((TileEntityPlatform) tile).firstTickCheck = false;
                return 1;
            }
        }

        return 0;
    }

    public boolean noCollide()
    {
        return this.noCollide;
    }

    public void markNoCollide(int y, boolean b)
    {
        BlockEntity te;
        final int x = this.getBlockPos().getX();
        final int z = this.getBlockPos().getZ();
        y += this.getBlockPos().getY();
        te = this.getLevel().getBlockEntity(new BlockPos(x, y, z));
        if (te instanceof TileEntityPlatform)
        {
            ((TileEntityPlatform) te).noCollide = b;
        }
        te = this.getLevel().getBlockEntity(new BlockPos(x + 1, y, z));
        if (te instanceof TileEntityPlatform)
        {
            ((TileEntityPlatform) te).noCollide = b;
        }
        te = this.getLevel().getBlockEntity(new BlockPos(x, y, z + 1));
        if (te instanceof TileEntityPlatform)
        {
            ((TileEntityPlatform) te).noCollide = b;
        }
        te = this.getLevel().getBlockEntity(new BlockPos(x + 1, y, z + 1));
        if (te instanceof TileEntityPlatform)
        {
            ((TileEntityPlatform) te).noCollide = b;
        }
    }

    public boolean lightEnabled()
    {
        return this.lightOn;
    }

    public int lightColor()
    {
        return this.colorState;
    }

    public boolean isMoving()
    {
        return this.moving;
    }

    public boolean shouldRenderMovingPanel()
    {
        return !this.moving || this.deltaY > 0;
    }

    public void stopMoving()
    {
        this.moving = false;
    }

    public float getYOffset(float partialTicks)
    {
        Player p = GalacticraftCore.proxy.getLocalPlayer();
        if (this.moving && p != null)
        {
            float playerY = (float) (p.yOld + (p.getY() - p.yOld) * (double) partialTicks);
            return (playerY - this.getBlockPos().getY() - BlockPlatform.HEIGHT);
        } else
            return 0.0F;
    }


    public int getBlendedLight()
    {
        int j = 0, k = 0;
        int light = BlockUtil.packedLight(this.getLevel(), this.getBlockPos().above());
        j += light % 65536;
        k += light / 65536;
        light = BlockUtil.packedLight(this.getLevel(), this.getBlockPos().offset(1, 1, 0));
        j += light % 65536;
        k += light / 65536;
        light = BlockUtil.packedLight(this.getLevel(), this.getBlockPos().offset(0, 1, 1));
        j += light % 65536;
        k += light / 65536;
        light = BlockUtil.packedLight(this.getLevel(), this.getBlockPos().offset(1, 1, 1));
        j += light % 65536;
        k += light / 65536;
        return j / 4 + k * 16384;
    }

    public float getMeanLightX(float yOffset)
    {
        float a = (float) (this.lightA % 65536);
        float b = (float) (this.lightB % 65536);
        float f = yOffset / deltaY;
        return (1 - f) * a + f * b;
    }

    public float getMeanLightZ(float yOffset)
    {
        float a = (float) (this.lightA / 65536);
        float b = (float) (this.lightB / 65536);
        float f = yOffset / deltaY;
        return (1 - f) * a + f * b;
    }

    private boolean motionObstructed(Player player, BlockPos destination)
    {
        BlockPos origin = this.getBlockPos();
        double height = SolarEnvironment.isOrbitLevel(this.getLevel()) ? 1D : BlockPlatform.HEIGHT;
        double dy = destination.getY() + height - player.getY();
        var sweep = player.getBoundingBox().expandTowards(0D, dy, 0D);
        var context = CollisionContext.of(player);
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(sweep.minX, sweep.minY, sweep.minZ),
            BlockPos.containing(sweep.maxX, sweep.maxY, sweep.maxZ)))
        {
            if (!this.getLevel().hasChunkAt(pos))
            {
                return true;
            }
            BlockState state = this.getLevel().getBlockState(pos);
            boolean endpoint = (pos.getY() == origin.getY() || pos.getY() == destination.getY())
                && pos.getX() >= origin.getX() && pos.getX() <= origin.getX() + 1
                && pos.getZ() >= origin.getZ() && pos.getZ() <= origin.getZ() + 1;
            if (endpoint && state.is(GCBlocks.platform))
            {
                continue;
            }
            for (AABB box : state.getCollisionShape(this.getLevel(), pos, context).toAabbs())
            {
                if (box.move(pos).intersects(sweep))
                {
                    return true;
                }
            }
        }

        return false;
    }
}
