/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

import java.util.Optional;
import micdoodle8.mods.galacticraft.api.entity.IEntityBreathable;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.items.ItemBasic;
import micdoodle8.mods.galacticraft.core.items.ItemCanisterGeneric;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.InteractGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraftforge.event.ForgeEventFactory;

public class EntityAlienVillager extends AbstractVillager implements IEntityBreathable
{
    private static final int TRADE_STOCK = 7;
    private int restockDelay;

    public EntityAlienVillager(Level level)
    {
        this(GCEntityTypes.ALIEN_VILLAGER.get(), level);
    }

    public EntityAlienVillager(EntityType<? extends EntityAlienVillager> type, Level level)
    {
        super(type, level);
        ((GroundPathNavigation) this.getNavigation()).setCanOpenDoors(true);
        this.setPersistenceRequired();
        this.setCanPickUpLoot(true);
    }

    public static AttributeSupplier.Builder createAttributes()
    {
        return Villager.createAttributes().add(Attributes.MOVEMENT_SPEED, 0.5D);
    }

    @Override
    protected void registerGoals()
    {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Zombie.class, 8F, 0.6D, 0.6D));
        this.goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        this.goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        this.goalSelector.addGoal(4, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(9, new InteractGoal(this, Player.class, 3F, 1F));
        this.goalSelector.addGoal(9, new RandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8F));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand)
    {
        if (player.getItemInHand(hand).getItem() instanceof SpawnEggItem || !this.isAlive()
                || this.isTrading() || this.isBaby() || player.isShiftKeyDown())
        {
            return super.mobInteract(player, hand);
        }

        if (player instanceof ServerPlayer serverPlayer && !this.getOffers().isEmpty())
        {
            GCPlayerStats stats = GCPlayerStats.get(serverPlayer);
            if (stats != null && !stats.getFrequencyModuleInSlot().isEmpty())
            {
                this.setTradingPlayer(player);
                this.openTradingScreen(player, this.getDisplayName(), 1);
            }
            else if (stats != null && stats.getChatCooldown() == 0)
            {
                player.sendSystemMessage(Component.translatable("gui.village.warning.no_freq_mod"));
                stats.setChatCooldown(20);
            }
            player.awardStat(Stats.TALKED_TO_VILLAGER);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean wantsToPickUp(ServerLevel level, ItemStack stack)
    {
        return stack.is(Items.BREAD) || stack.is(Items.POTATO) || stack.is(Items.CARROT)
                || stack.is(Items.WHEAT) || stack.is(Items.WHEAT_SEEDS);
    }

    @Override
    protected void pickUpItem(ServerLevel level, ItemEntity item)
    {
        InventoryCarrier.pickUpItem(level, this, this, item);
    }

    @Override
    protected void updateTrades(ServerLevel level)
    {
        this.sell(new ItemStack(GCItems.oxMask), 1, 2);
        this.sell(GCItemData.fromLegacyMetadata(GCItems.oxTankLight, 1, 235), 3, 4);
        this.sell(new ItemStack(GCItems.oxygenGear), 3, 4);
        this.sell(GCItemData.fromLegacyMetadata(GCItems.fuelCanister, 1, 317), 3, 4);
        this.sell(GCItemData.variantStack(GCItems.parachute, 1, 0), 1, 2);
        this.sell(GCItemData.fromLegacyMetadata(GCItems.battery, 1, 58), 2, 4);
        this.exchange(GCItemData.fromLegacyMetadata(GCItems.oilCanister, 1, ItemCanisterGeneric.EMPTY), 1, 1,
                GCItemData.fromLegacyMetadata(GCItems.foodItem, 1, 1));
        this.sell(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, ItemBasic.WAFER_BASIC), 3, 4);
        ItemStack buggy = GCItemData.variantStack(GCItems.schematic, 1, 0);
        ItemStack rocket = GCItemData.variantStack(GCItems.schematic, 1, 1);
        this.exchange(buggy, 3, 5, rocket);
        this.exchange(rocket, 3, 5, buggy);
        this.exchange(GCItemData.fromLegacyMetadata(GCItems.basicItem, 2, 3), 1, 1,
                GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 6));
        this.exchange(GCItemData.fromLegacyMetadata(GCItems.basicItem, 2, 4), 1, 1,
                GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 7));
        this.offers.add(new MerchantOffer(new ItemCost(Blocks.JUNGLE_SAPLING, this.price(11, 39)), currency(1), TRADE_STOCK, 1, 0F));
    }

    private void sell(ItemStack item, int min, int max)
    {
        this.offers.add(new MerchantOffer(cost(currency(this.price(min, max))), item, TRADE_STOCK, 1, 0F));
    }

    private void exchange(ItemStack input, int min, int max, ItemStack result)
    {
        this.offers.add(new MerchantOffer(cost(input), Optional.of(cost(currency(this.price(min, max)))), result, TRADE_STOCK, 1, 0F));
    }

    private static ItemStack currency(int count)
    {
        return GCItemData.fromLegacyMetadata(GCItems.itemBasicMoon, count, 2);
    }

    private static ItemCost cost(ItemStack stack)
    {
        return new ItemCost(stack.typeHolder(), stack.getCount(), DataComponentExactPredicate.allOf(stack.getComponents()));
    }

    private int price(int min, int max)
    {
        return min + this.getRandom().nextInt(max - min + 1);
    }

    @Override
    protected void rewardTradeXp(MerchantOffer offer)
    {
        int experience = 3 + this.getRandom().nextInt(4);
        if (offer.getUses() == 1 || offer.isOutOfStock() || this.getRandom().nextInt(5) == 0)
        {
            this.restockDelay = 40;
            experience += 5;
        }
        if (offer.shouldRewardExp() && this.level() instanceof ServerLevel level)
        {
            ExperienceOrb.award(level, this.position().add(0, 0.5, 0), experience);
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level)
    {
        super.customServerAiStep(level);
        if (!this.isTrading() && this.restockDelay > 0 && --this.restockDelay == 0)
        {
            this.getOffers().stream().filter(MerchantOffer::isOutOfStock).forEach(MerchantOffer::resetUses);
            this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200));
        }
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output)
    {
        super.addAdditionalSaveData(output);
        output.putInt("RestockDelay", this.restockDelay);
    }

    @Override
    public void readAdditionalSaveData(ValueInput input)
    {
        super.readAdditionalSaveData(input);
        this.restockDelay = input.getIntOr("RestockDelay", 0);
        if (this.offers == null || this.offers.isEmpty())
        {
            input.read("Offers", CompoundTag.CODEC).ifPresent(tag -> this.loadLegacyOffers(tag, input));
        }
        if (this.getInventory().isEmpty())
        {
            input.read("Inventory", ExtraCodecs.NBT).filter(ListTag.class::isInstance).map(ListTag.class::cast).ifPresent(items -> {
                for (int slot = 0; slot < items.size(); slot++)
                {
                    CompoundTag saved = items.getCompoundOrEmpty(slot);
                    if (saved.contains("Count"))
                    {
                        var stack = readLegacyStack(saved, input);
                        if (!stack.isEmpty())
                        {
                            this.getInventory().addItem(stack);
                        }
                    }
                }
            });
        }
    }

    private void loadLegacyOffers(CompoundTag tag, ValueInput input)
    {
        var legacy = new MerchantOffers();
        var recipes = tag.getListOrEmpty("Recipes");
        for (int i = 0; i < recipes.size(); i++)
        {
            CompoundTag offer = recipes.getCompoundOrEmpty(i);
            if (!offer.contains("buy") || !offer.contains("sell"))
            {
                continue;
            }
            ItemStack payment = readLegacyStack(offer.getCompoundOrEmpty("buy"), input);
            CompoundTag extraTag = offer.getCompoundOrEmpty("buyB");
            ItemStack extra = readLegacyStack(extraTag, input);
            ItemStack result = readLegacyStack(offer.getCompoundOrEmpty("sell"), input);
            if (!payment.isEmpty() && !result.isEmpty() && (!extra.isEmpty() || extraTag.getIntOr("Count", 0) == 0))
            {
                legacy.add(new MerchantOffer(cost(payment), extra.isEmpty() ? Optional.empty() : Optional.of(cost(extra)),
                        result, offer.getIntOr("uses", 0), Math.max(1, offer.getIntOr("maxUses", TRADE_STOCK)), 1, 0F));
            }
        }
        if (!legacy.isEmpty())
        {
            this.offers = legacy;
        }
    }

    private static ItemStack readLegacyStack(CompoundTag stack, ValueInput input)
    {
        return stack.isEmpty() ? ItemStack.EMPTY : GCItemData.readSavedStack(stack, input.lookup(), 1343).result().orElse(ItemStack.EMPTY);
    }

    @Override
    public EntityAlienVillager getBreedOffspring(ServerLevel level, AgeableMob partner)
    {
        return GCEntityTypes.ALIEN_VILLAGER.get().create(level, EntitySpawnReason.BREEDING);
    }

    @Override
    public float getVoicePitch()
    {
        return (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 0.2F + 0.5F;
    }

    @Override
    protected SoundEvent getAmbientSound()
    {
        return this.isTrading() ? SoundEvents.VILLAGER_TRADE : SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source)
    {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound()
    {
        return SoundEvents.VILLAGER_DEATH;
    }

    @Override
    public boolean canBreath()
    {
        return true;
    }

    @Override
    public boolean canBeLeashed()
    {
        return false;
    }

    @Override
    public void thunderHit(ServerLevel level, LightningBolt lightningBolt)
    {
        var witchType = GCEntityTypes.EVOLVED_WITCH.get();
        if (!this.isRemoved() && ForgeEventFactory.canLivingConvert(this, witchType, ticks -> {}))
        {
            var witch = this.convertTo(witchType, ConversionParams.single(this, false, false), EntitySpawnReason.CONVERSION,
                    converted -> {
                        ForgeEventFactory.onFinalizeSpawn(converted, level, level.getCurrentDifficultyAt(converted.blockPosition()),
                                EntitySpawnReason.CONVERSION, null);
                        ForgeEventFactory.onLivingConvert(this, converted);
                    });
            if (witch != null)
            {
                return;
            }
        }
        super.thunderHit(level, lightningBolt);
    }

}
