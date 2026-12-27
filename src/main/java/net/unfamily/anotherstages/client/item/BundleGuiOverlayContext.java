package net.unfamily.anotherstages.client.item;

/**
 * Thread-local GUI render flag for the Stage Bundle overlay on 1.21.1.
 * Item properties have no {@code ItemDisplayContext}, and {@code getModel}
 * evaluates overrides before {@code ItemRenderer.render}, so the GUI item
 * draw path must mark the context around model resolution.
 */
public final class BundleGuiOverlayContext {
    private static final ThreadLocal<Integer> DEPTH = ThreadLocal.withInitial(() -> 0);

    private BundleGuiOverlayContext() {}

    public static void pushGui() {
        DEPTH.set(DEPTH.get() + 1);
    }

    public static void popGui() {
        int next = DEPTH.get() - 1;
        if (next <= 0) {
            DEPTH.remove();
        } else {
            DEPTH.set(next);
        }
    }

    public static boolean isGuiRender() {
        return DEPTH.get() > 0;
    }
}
