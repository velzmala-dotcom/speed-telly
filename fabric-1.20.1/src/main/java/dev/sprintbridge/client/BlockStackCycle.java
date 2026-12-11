package dev.sprintbridge.client;

import dev.sprintbridge.core.AimRandom;
import java.util.Arrays;
import net.minecraft.block.Block;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EmptyBlockView;
import static dev.sprintbridge.client.Legacy.*;

/** Select the next hotbar slot using the same local selection as the scroll wheel. */
final class BlockStackCycle {
    private static final ClassValue<Boolean> HAS_PLAIN_USE = new ClassValue<Boolean>() {
        @Override protected Boolean computeValue(Class<?> type) {
            // Blocks with their own Use action (chests, crafting tables, doors...) are not bridge blocks.
            for (java.lang.reflect.Method m : type.getMethods()) {
                Class<?>[] p = m.getParameterTypes();
                if (p.length == 6 && p[0] == BlockState.class && p[1] == net.minecraft.world.World.class
                        && p[2] == BlockPos.class && p[3] == net.minecraft.entity.player.PlayerEntity.class
                        && p[4] == net.minecraft.util.Hand.class && p[5] == net.minecraft.util.hit.BlockHitResult.class) {
                    return m.getDeclaringClass() == net.minecraft.block.AbstractBlock.class;
                }
            }
            return !BlockWithEntity.class.isAssignableFrom(type);
        }
    };

    static boolean eligible(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof BlockItem)) return false;
        Block block = ((BlockItem) stack.getItem()).getBlock();
        return block.getDefaultState().isFullCube(EmptyBlockView.INSTANCE, BlockPos.ORIGIN) && HAS_PLAIN_USE.get(block.getClass());
    }

    private int slot = -1;
    private int switchAt, visitLeft;
    private final Item[] items = new Item[9];
    private final int[] remaining = new int[items.length];
    private final long[] lastUse = new long[items.length];

    void reset() {
        slot = -1;
        Arrays.fill(items, null);
        Arrays.fill(lastUse, -100);
    }

    void placed(PlayerInventory inventory, long tick, boolean creative) {
        int selected = inventory.selectedSlot;
        if (slot == selected && visitLeft > 0) visitLeft--;
        if (!creative) remaining[selected] = Math.max(0, remaining[selected] - 1);
        lastUse[selected] = tick;
        update(inventory, tick);
    }

    boolean update(PlayerInventory inventory, long tick) {
        int selected = inventory.selectedSlot;
        for (int i = 0; i < items.length; i++) {
            ItemStack observed = inventory.getStack(i);
            boolean idle = tick - lastUse[i] > 20;
            if ((count(observed) > 0 && item(observed) != items[i]) || idle) {
                if (i == slot && item(observed) != items[i]) slot = -1;
                items[i] = item(observed);
                remaining[i] = count(observed);
            } else {
                remaining[i] = Math.min(remaining[i], count(observed));
            }
        }
        ItemStack stack = inventory.getStack(selected);
        boolean currentEligible = eligible(stack);
        if (count(stack) > 0 && !(item(stack) instanceof BlockItem)) {
            slot = -1;
            return false;
        }
        if (currentEligible) {
            if (selected != slot) track(selected);
            if (remaining[selected] > switchAt && visitLeft > 0) return true;
        }
        for (int offset = 1; offset < items.length; offset++) {
            int next = (selected + offset) % items.length;
            if (remaining[next] > 0 && eligible(inventory.getStack(next))) {
                inventory.selectedSlot = next;
                track(next);
                return true;
            }
        }
        return currentEligible && remaining[selected] > 0;
    }

    private void track(int selected) {
        slot = selected;
        int count = remaining[selected];
        switchAt = count <= 4 ? 0 : (int) Math.round(count * AimRandom.current().nextDouble(.40, .60));
        visitLeft = count - switchAt;
    }
}
