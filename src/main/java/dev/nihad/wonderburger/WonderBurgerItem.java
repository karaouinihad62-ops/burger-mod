package dev.nihad.wonderburger;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

public class WonderBurgerItem extends Item {
    public WonderBurgerItem(Settings settings) {
        super(settings);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        ItemStack result = super.finishUsing(stack, world, user);
        if (world instanceof ServerWorld && user instanceof PlayerEntity) {
            wonder((ServerWorld) world, (PlayerEntity) user);
        }
        return result;
    }

    private static void wonder(ServerWorld world, PlayerEntity player) {
        Random random = world.random;
        // always: a short burst of super powers
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 20 * 20, 1));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 20 * 20, 2));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 20 * 20, 0));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 8 * 20, 1));

        double x = player.getX(), y = player.getY(), z = player.getZ();
        world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, x, y + 1.0, z, 30, 0.6, 0.8, 0.6, 0.1);
        world.spawnParticles(ParticleTypes.NOTE, x, y + 2.2, z, 8, 0.5, 0.2, 0.5, 1.0);
        world.playSound(null, x, y, z, SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1F, 1.3F);

        // one random surprise
        switch (random.nextInt(7)) {
            case 0:
                player.setVelocity(player.getVelocity().x, 1.4, player.getVelocity().z);
                player.velocityModified = true;
                world.playSound(null, x, y, z, SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, SoundCategory.PLAYERS, 1F, 1F);
                say(player, "leap");
                break;
            case 1:
                List<SheepEntity> sheep = world.getEntitiesByClass(SheepEntity.class, new Box(x - 10, y - 5, z - 10, x + 10, y + 5, z + 10), s -> true);
                for (SheepEntity s : sheep) s.setColor(DyeColor.byId(random.nextInt(16)));
                say(player, "rainbow");
                break;
            case 2:
                for (int i = 0; i < 3; i++) {
                    world.spawnEntity(new FireworkRocketEntity(world, x + random.nextInt(5) - 2, y + 1, z + random.nextInt(5) - 2, firework(random)));
                }
                say(player, "fireworks");
                break;
            case 3:
                LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(world);
                if (bolt != null) {
                    bolt.refreshPositionAfterTeleport(x + 3, y, z);
                    bolt.setCosmetic(true); // light and sound only, no damage or fire
                    world.spawnEntity(bolt);
                }
                say(player, "lightning");
                break;
            case 4:
                Item[] food = {Items.BREAD, Items.COOKED_BEEF, Items.COOKIE, Items.APPLE, Items.COOKED_CHICKEN, Items.PUMPKIN_PIE};
                for (int i = 0; i < 6; i++) {
                    ItemEntity drop = new ItemEntity(world, x + random.nextInt(5) - 2, y + 4, z + random.nextInt(5) - 2,
                            new ItemStack(food[random.nextInt(food.length)]));
                    world.spawnEntity(drop);
                }
                say(player, "rain");
                break;
            case 5:
                for (int i = 0; i < 3; i++) {
                    ChickenEntity chick = EntityType.CHICKEN.create(world);
                    if (chick == null) continue;
                    chick.refreshPositionAfterTeleport(x + random.nextInt(3) - 1, y, z + random.nextInt(3) - 1);
                    chick.setBreedingAge(-24000);
                    chick.setCustomName(new TranslatableText("entity.wonder_burger.chick"));
                    world.spawnEntity(chick);
                }
                say(player, "chicks");
                break;
            default:
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 30 * 20, 0));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 30 * 20, 0));
                say(player, "glow");
                break;
        }
    }

    private static void say(PlayerEntity player, String key) {
        player.sendMessage(new TranslatableText("message.wonder_burger." + key), true);
    }

    private static ItemStack firework(Random random) {
        ItemStack rocket = new ItemStack(Items.FIREWORK_ROCKET);
        NbtCompound fireworks = rocket.getOrCreateSubTag("Fireworks");
        fireworks.putByte("Flight", (byte) 1);
        NbtList explosions = new NbtList();
        NbtCompound explosion = new NbtCompound();
        explosion.putByte("Type", (byte) random.nextInt(5));
        explosion.putByte("Trail", (byte) 1);
        explosion.putByte("Flicker", (byte) 1);
        explosion.putIntArray("Colors", new int[]{DyeColor.byId(random.nextInt(16)).getFireworkColor(), DyeColor.byId(random.nextInt(16)).getFireworkColor()});
        explosions.add(explosion);
        fireworks.put("Explosions", explosions);
        return rocket;
    }
}
