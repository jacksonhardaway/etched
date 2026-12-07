package gg.moonflower.etched.client.screen;

import gg.moonflower.etched.core.Etched;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Registers this mod's container screens.
 * <p>
 * In 26.1 {@link MenuScreens#register} and {@code MenuScreens.ScreenConstructor} are package private in
 * the unobfuscated game jar (Fabric's {@code fabric-transitive-access-wideners-v1} widens both at
 * runtime, but this project compiles with plain {@code javac} against the unwidened jar, so neither can
 * be referenced directly and no Fabric API replacement exists). To avoid an access widener or a mixin
 * just for this, registration goes through a reflective call with a {@link Proxy} implementing the
 * package private {@code ScreenConstructor} interface. Vanilla's own {@code fromPacket} logic is
 * mirrored in the handler.
 *
 * @param <M> The menu type
 */
public final class EtchedMenuScreens {

    public interface Factory<M extends AbstractContainerMenu> {
        Screen create(M menu, Inventory inventory, Component title);
    }

    // TODO(fabric): replace with a direct MenuScreens.register call (or an access widener) as soon as the
    //  project is built through Loom, which applies the Fabric access wideners to the game jar.
    private static final Method REGISTER;
    private static final Class<?> SCREEN_CONSTRUCTOR;

    static {
        Method register = null;
        Class<?> screenConstructor = null;
        try {
            screenConstructor = Class.forName("net.minecraft.client.gui.screens.MenuScreens$ScreenConstructor");
            register = MenuScreens.class.getDeclaredMethod("register", MenuType.class, screenConstructor);
            register.setAccessible(true);
        } catch (ReflectiveOperationException e) {
            Etched.LOGGER.error("Failed to resolve MenuScreens.register, container screens will not open", e);
        }
        REGISTER = register;
        SCREEN_CONSTRUCTOR = screenConstructor;
    }

    private EtchedMenuScreens() {
    }

    @SuppressWarnings("unchecked")
    public static <M extends AbstractContainerMenu> void register(MenuType<M> type, Factory<M> factory) {
        if (REGISTER == null || SCREEN_CONSTRUCTOR == null) {
            return;
        }

        InvocationHandler handler = new ScreenConstructorHandler<>(factory);
        Object constructor = Proxy.newProxyInstance(SCREEN_CONSTRUCTOR.getClassLoader(), new Class<?>[]{SCREEN_CONSTRUCTOR}, handler);
        try {
            REGISTER.invoke(null, type, constructor);
        } catch (ReflectiveOperationException e) {
            Etched.LOGGER.error("Failed to register screen for menu type", e);
        }
    }

    private static final class ScreenConstructorHandler<M extends AbstractContainerMenu> implements InvocationHandler {

        private final Factory<M> factory;

        private ScreenConstructorHandler(Factory<M> factory) {
            this.factory = factory;
        }

        @SuppressWarnings("unchecked")
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            switch (method.getName()) {
                case "create":
                    return this.factory.create((M) args[0], (Inventory) args[1], (Component) args[2]);
                case "fromPacket": {
                    Component title = (Component) args[0];
                    MenuType<M> type = (MenuType<M>) args[1];
                    Minecraft minecraft = (Minecraft) args[2];
                    int containerId = (Integer) args[3];
                    Inventory inventory = minecraft.player.getInventory();
                    Screen screen = this.factory.create(type.create(containerId, inventory), inventory, title);
                    minecraft.player.containerMenu = ((MenuAccess<M>) screen).getMenu();
                    minecraft.setScreen(screen);
                    return null;
                }
                case "equals":
                    return proxy == args[0];
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "toString":
                    return "EtchedScreenConstructor[" + this.factory + "]";
                default:
                    return null;
            }
        }
    }
}
