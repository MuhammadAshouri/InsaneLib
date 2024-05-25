package insane96mcp.insanelib.util;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.math.NumberUtils;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MCUtils {
	/**
	 * Returns the current speed of the player compared to his normal speed
	 */
	public static double getMovementSpeedRatio(LivingEntity livingEntity) {
		double baseMS = 0.1d;
		if (livingEntity.isSprinting()) {
			baseMS += 0.029999999329447746;
		}

		double entityMS = livingEntity.getAttributeValue(Attributes.MOVEMENT_SPEED);
		return entityMS / baseMS;
	}

	/**
	 * Applies a modifier to the Living Entity. If the attribute is max_health also sets entity's health to his max health
	 * @return true if the modifier was applied
	 */
	public static boolean applyModifier(LivingEntity entity, Holder<Attribute> attribute, UUID uuid, String name, double amount, AttributeModifier.Operation operation, boolean permanent) {
		AttributeInstance attributeInstance = entity.getAttribute(attribute);
		if (attributeInstance != null) {
			if (attributeInstance.getModifier(uuid) != null)
				return false;
			AttributeModifier modifier = new AttributeModifier(uuid, name, amount, operation);
			if (permanent)
				attributeInstance.addPermanentModifier(modifier);
			else
				attributeInstance.addTransientModifier(modifier);

			if (attribute == Attributes.MAX_HEALTH)
				entity.setHealth(entity.getMaxHealth());
			return true;
		}
		return false;
	}

	/**
	 * Applies a permanent modifier to the Living Entity. If the attribute is max_health also sets entity's health to his max health
	 * @return true if the modifier was applied
	 */
	public static boolean applyModifier(LivingEntity entity, Holder<Attribute> attribute, UUID uuid, String name, double amount, AttributeModifier.Operation operation) {
		return applyModifier(entity, attribute, uuid, name, amount, operation, true);
	}

	/**
	 * Sets the value of an attribute
	 * @return true if the override was successful
	 */
	public static boolean setAttributeValue(LivingEntity entity, Holder<Attribute> attribute, double value) {
		AttributeInstance attributeInstance = entity.getAttribute(attribute);
		if (attributeInstance != null) {
			attributeInstance.setBaseValue(value);

			if (attribute == Attributes.MAX_HEALTH)
				entity.setHealth(entity.getMaxHealth());

			return true;
		}
		return false;
	}

	public static boolean hurtIgnoreInvuln(LivingEntity hurtEntity, DamageSource source, float amount) {
		int hurtResistantTime = hurtEntity.invulnerableTime;
		hurtEntity.invulnerableTime = 0;
		boolean attacked = hurtEntity.hurt(source, amount);
		hurtEntity.invulnerableTime = hurtResistantTime;
		return attacked;
	}

	public static boolean isAdvancementDone(ServerPlayer player, ResourceLocation advancementId) {
		AdvancementHolder advancement = player.server.getAdvancements().get(advancementId);
		if (advancement == null)
			return false;

		return player.getAdvancements().getOrStartProgress(advancement).isDone();
	}

	/**
	 * Returns true if the entity has a HARMFUL effect
	 */
	public static boolean hasNegativeEffect(LivingEntity entity) {
		for (MobEffectInstance mobEffectInstance : entity.getActiveEffects()) {
			if (entity.hasEffect(mobEffectInstance.getEffect()) && mobEffectInstance.getEffect().value().getCategory().equals(MobEffectCategory.HARMFUL))
				return true;
		}
		return false;
	}

	/**
	 * Same as hasNegativeEffect but also checks if the duration of the effect is higher than 7.5 seconds
	 */
	public static boolean hasLongNegativeEffect(LivingEntity entity) {
		for (MobEffectInstance mobEffectInstance : entity.getActiveEffects()) {
			if (entity.hasEffect(mobEffectInstance.getEffect()) && mobEffectInstance.getEffect().value().getCategory().equals(MobEffectCategory.HARMFUL) && mobEffectInstance.getDuration() > 150)
				return true;
		}
		return false;
	}

	/**
	 * Returns a spawnable Y spot for the entity at the given x, y, z. Returns level.getMinBuildHeight() - 1 when no spawn spots are found, otherwise the Y coord
	 */
	public static int getFittingY(EntityType<?> entityType, BlockPos pos, Level level, int minRelativeY) {
		int height = (int) Math.ceil(entityType.getHeight());
		int fittingYPos = level.getMinBuildHeight() - 1;
		for (int y = pos.getY(); y > pos.getY() - minRelativeY; y--) {
			boolean viable = true;
			BlockPos p = new BlockPos(pos.getX(), y, pos.getZ());
			for (int i = 0; i < height; i++) {
				if (level.getBlockState(p.above(i)).blocksMotion()) {
					viable = false;
					break;
				}
			}
			if (!viable)
				continue;
			fittingYPos = y;
			if (!level.getBlockState(p.below()).blocksMotion())
				continue;
			return y;
		}
		return fittingYPos;
	}

	/**
	 * Creates a MobEffectInstance with the possibility to prevent it from being cured
	 */
	public static MobEffectInstance createEffectInstance(Holder<MobEffect> mobEffect, int duration, int amplifier, boolean ambient, boolean showParticles, boolean showIcon, boolean canBeCured) {
		MobEffectInstance effectInstance = new MobEffectInstance(mobEffect, duration, amplifier, ambient, showParticles, showIcon);
		if (!canBeCured)
			effectInstance.getCures().clear();
		return effectInstance;
	}

	public static ArrayList<MobEffectInstance> parseMobEffectsList(List<? extends String> list) {
		ArrayList<MobEffectInstance> mobEffectInstances = new ArrayList<>();
		for (String s : list) {
			MobEffectInstance mobEffectInstance = parseEffectInstance(s);
			if (mobEffectInstance != null)
				mobEffectInstances.add(mobEffectInstance);
		}
		return mobEffectInstances;
	}

	/**
	 * Parses a string with the following format effect_id,duration,amplifier
	 */
	@Nullable
	public static MobEffectInstance parseEffectInstance(String s) {
		String[] split = s.split(",");
		if (split.length != 3) {
			LogHelper.warn("Invalid Mob Effect \"%s\"", s);
			return null;
		}

		ResourceLocation effectId = ResourceLocation.tryParse(split[0]);
		if (effectId == null) {
			LogHelper.warn("%s mob effect is not valid", split[0]);
			return null;
		}
		if (!BuiltInRegistries.MOB_EFFECT.containsKey(effectId)) {
			LogHelper.warn("%s mob effect seems to not exist", split[0]);
			return null;
		}
		MobEffect effect = BuiltInRegistries.MOB_EFFECT.get(effectId);

		//Duration
		if (!NumberUtils.isParsable(split[1])) {
			LogHelper.warn(String.format("Invalid duration \"%s\" for Mob Effect", s));
			return null;
		}
		int duration = Integer.parseInt(split[1]);

		//Amplifier
		if (!NumberUtils.isParsable(split[2])) {
			LogHelper.warn(String.format("Invalid amplifier \"%s\" for Mob Effect", s));
			return null;
		}
		int amplifier = Integer.parseInt(split[2]);

		//noinspection ConstantConditions
		return new MobEffectInstance(Holder.direct(effect), duration, amplifier);
	}
}
