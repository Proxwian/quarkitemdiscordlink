package com.example.quarkitemdiscordlink;

import net.minecraft.server.level.ServerPlayer;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

public final class SdlinkBridge {
    private static final String[] BOT_CONTROLLER_CLASSES = {
            "com.hypherionmc.sdlink.core.discord.BotController",
            "com.hypherionmc.sdlink.core.BotController",
            "com.hypherionmc.sdlink.bot.BotController",
            "com.hypherionmc.sdlink.BotController",
            "me.hypherionmc.sdlink.core.discord.BotController",
            "me.hypherionmc.sdlink.core.BotController",
            "me.hypherionmc.sdlink.bot.BotController",
            "me.hypherionmc.sdlink.BotController"
    };

    private static final String[] AUTHOR_CLASSES = {
            "com.hypherionmc.sdlink.api.accounts.DiscordAuthor",
            "com.hypherionmc.sdlink.api.discord.DiscordAuthor",
            "com.hypherionmc.sdlink.api.objects.DiscordAuthor",
            "com.hypherionmc.sdlink.discord.DiscordAuthor",
            "me.hypherionmc.sdlink.api.accounts.DiscordAuthor",
            "me.hypherionmc.sdlink.api.discord.DiscordAuthor",
            "me.hypherionmc.sdlink.api.objects.DiscordAuthor",
            "me.hypherionmc.sdlink.discord.DiscordAuthor"
    };

    private static final String[] MESSAGE_BUILDER_CLASSES = {
            "com.hypherionmc.sdlink.api.messaging.discord.DiscordMessageBuilder",
            "com.hypherionmc.sdlink.api.discord.DiscordMessageBuilder",
            "com.hypherionmc.sdlink.api.objects.DiscordMessageBuilder",
            "com.hypherionmc.sdlink.discord.DiscordMessageBuilder",
            "me.hypherionmc.sdlink.api.messaging.discord.DiscordMessageBuilder",
            "me.hypherionmc.sdlink.api.discord.DiscordMessageBuilder",
            "me.hypherionmc.sdlink.api.objects.DiscordMessageBuilder",
            "me.hypherionmc.sdlink.discord.DiscordMessageBuilder"
    };

    private static final String[] MESSAGE_TYPE_CLASSES = {
            "com.hypherionmc.sdlink.api.messaging.MessageType",
            "com.hypherionmc.sdlink.api.discord.MessageType",
            "com.hypherionmc.sdlink.api.objects.MessageType",
            "com.hypherionmc.sdlink.discord.MessageType",
            "me.hypherionmc.sdlink.api.messaging.MessageType",
            "me.hypherionmc.sdlink.api.discord.MessageType",
            "me.hypherionmc.sdlink.api.objects.MessageType",
            "me.hypherionmc.sdlink.discord.MessageType"
    };

    private SdlinkBridge() {
    }

    public static void sendChatMessage(ServerPlayer player, String message) {
        try {
            if (!isBotReady()) {
                return;
            }

            Object author = createAuthor(player);
            Object messageType = enumValue(MESSAGE_TYPE_CLASSES, "CHAT")
                    .or(() -> enumValue(MESSAGE_TYPE_CLASSES, "CUSTOM"))
                    .orElseThrow(() -> new ReflectiveOperationException("No supported SDLink MessageType found"));

            Object builder = instantiateFirst(MESSAGE_BUILDER_CLASSES, messageType);
            invokeFluent(builder, "message", String.class, message);
            invokeFluent(builder, "author", author.getClass(), author);

            Object discordMessage = builder.getClass().getMethod("build").invoke(builder);
            discordMessage.getClass().getMethod("sendMessage").invoke(discordMessage);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            QuarkItemDiscordLink.LOGGER.warn("Unable to send Quark item share to Simple Discord Link", exception);
        }
    }

    private static boolean isBotReady() throws ReflectiveOperationException {
        Object controller = firstSingleton(BOT_CONTROLLER_CLASSES);
        if (controller == null) {
            throw new ClassNotFoundException("No supported SDLink BotController found");
        }

        Method isBotReady = controller.getClass().getMethod("isBotReady");
        Object result = isBotReady.invoke(controller);
        return result instanceof Boolean ready && ready;
    }

    private static Object createAuthor(ServerPlayer player) throws ReflectiveOperationException {
        Class<?> authorClass = firstClass(AUTHOR_CLASSES)
                .orElseThrow(() -> new ClassNotFoundException("No supported SDLink DiscordAuthor found"));

        Method factory = authorClass.getMethod("of", String.class, String.class, String.class);
        return factory.invoke(null,
                player.getDisplayName().getString(),
                player.getStringUUID(),
                player.getGameProfile().getName());
    }

    private static Object instantiateFirst(String[] classNames, Object constructorArgument) throws ReflectiveOperationException {
        Class<?> argumentClass = constructorArgument.getClass();
        for (String className : classNames) {
            Optional<Class<?>> maybeClass = loadClass(className);
            if (maybeClass.isEmpty()) {
                continue;
            }

            Class<?> builderClass = maybeClass.get();
            for (var constructor : builderClass.getConstructors()) {
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                if (parameterTypes.length == 1 && parameterTypes[0].isAssignableFrom(argumentClass)) {
                    return constructor.newInstance(constructorArgument);
                }
            }
        }

        throw new ClassNotFoundException("No supported SDLink DiscordMessageBuilder found");
    }

    private static void invokeFluent(Object target, String methodName, Class<?> preferredType, Object value) throws ReflectiveOperationException {
        for (Method method : target.getClass().getMethods()) {
            Class<?>[] parameterTypes = method.getParameterTypes();
            if (method.getName().equals(methodName)
                    && parameterTypes.length == 1
                    && parameterTypes[0].isAssignableFrom(preferredType)) {
                method.invoke(target, value);
                return;
            }
        }

        throw new NoSuchMethodException(target.getClass().getName() + "#" + methodName);
    }

    private static Optional<Object> enumValue(String[] classNames, String name) {
        for (String className : classNames) {
            Optional<Class<?>> maybeClass = loadClass(className);
            if (maybeClass.isPresent() && maybeClass.get().isEnum()) {
                try {
                    @SuppressWarnings({"unchecked", "rawtypes"})
                    Object value = Enum.valueOf((Class<? extends Enum>) maybeClass.get(), name);
                    return Optional.of(value);
                } catch (IllegalArgumentException ignored) {
                }
            }
        }

        return Optional.empty();
    }

    private static Object firstSingleton(String[] classNames) throws ReflectiveOperationException {
        for (String className : classNames) {
            Optional<Class<?>> maybeClass = loadClass(className);
            if (maybeClass.isEmpty()) {
                continue;
            }

            Class<?> clazz = maybeClass.get();
            for (String fieldName : new String[]{"INSTANCE", "instance"}) {
                try {
                    Field field = clazz.getField(fieldName);
                    return field.get(null);
                } catch (NoSuchFieldException ignored) {
                }
            }

            try {
                Method method = clazz.getMethod("getInstance");
                return method.invoke(null);
            } catch (NoSuchMethodException ignored) {
            }
        }

        return null;
    }

    private static Optional<Class<?>> firstClass(String[] classNames) {
        for (String className : classNames) {
            Optional<Class<?>> clazz = loadClass(className);
            if (clazz.isPresent()) {
                return clazz;
            }
        }

        return Optional.empty();
    }

    private static Optional<Class<?>> loadClass(String className) {
        try {
            return Optional.of(Class.forName(className));
        } catch (ClassNotFoundException ignored) {
            return Optional.empty();
        }
    }
}
