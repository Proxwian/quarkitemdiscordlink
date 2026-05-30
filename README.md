# Quark Item Discord Link

Forge 1.20.1 server-side compatibility mod for Quark and Simple Discord Link.

When Quark posts an item-sharing chat component, this mod detects the item hover payload and sends a matching chat message through Simple Discord Link.

## Build

```powershell
gradle build
```

or, if you add a Gradle wrapper:

```powershell
.\gradlew build
```

The mod is intentionally compiled only against Forge. It uses reflection for Simple Discord Link so it can tolerate minor SDLink API package differences.

## Runtime Requirements

- Minecraft `1.20.1`
- Forge `47.x`
- Quark `4.0+`
- Simple Discord Link `2.0+`
- CraterLib, as required by Simple Discord Link

Install the built jar on the dedicated server with Quark and Simple Discord Link.
