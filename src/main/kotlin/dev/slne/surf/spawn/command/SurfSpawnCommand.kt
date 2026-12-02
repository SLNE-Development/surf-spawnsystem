package dev.slne.surf.spawn.command

import dev.jorel.commandapi.kotlindsl.*
import dev.slne.surf.api.core.messages.adventure.getPointer
import dev.slne.surf.api.core.messages.joinToComponent
import dev.slne.surf.core.api.SurfCoreApi
import dev.slne.surf.spawn.command.argument.spawnArgument
import dev.slne.surf.spawn.config.SingleSpawnConfig
import dev.slne.surf.spawn.permission.PermissionRegistry
import dev.slne.surf.spawn.service.spawnService
import dev.slne.surf.spawn.spawnConfigManager
import net.kyori.adventure.identity.Identity
import net.kyori.adventure.text.event.ClickEvent
import org.bukkit.Bukkit

fun surfSpawnCommand() = commandTree("surfSpawn") {
    withPermission(PermissionRegistry.COMMAND_SURF_SPAWN)

    literalArgument("set") {
        stringArgument("spawnName") {
            playerExecutor { player, args ->
                val spawnName: String by args

                spawnService.addSpawn(spawnName, player.location)

                SurfCoreApi.sendTranslated(player, "spawnsystem.set.saved", "spawn" to spawnName)
            }
        }
    }

    literalArgument("reload") {
        anyExecutor { executor, _ ->
            spawnConfigManager.reload()
            spawnService.reloadSpawns()

            SurfCoreApi.sendTranslated(executor, "spawnsystem.reload.reloaded")
        }
    }

    literalArgument("delete") {
        spawnArgument("spawn") {
            anyExecutor { executor, args ->
                val spawn: SingleSpawnConfig by args

                spawnService.deleteSpawn(spawn.spawnName)

                SurfCoreApi.sendTranslated(executor, "spawnsystem.delete.deleted", "spawn" to spawn.spawnName)
            }
        }
    }

    literalArgument("list") {
        anyExecutor { executor, _ ->
            val spawns = spawnService.getSpawns()

            if (spawns.isEmpty()) {
                SurfCoreApi.sendTranslated(executor, "spawnsystem.list.empty")
                return@anyExecutor
            }

            val entries = spawns.joinToComponent { spawn ->
                SurfCoreApi.translate(executor, "spawnsystem.list.entry", "spawn" to spawn.spawnName)
                    .clickEvent(ClickEvent.callback {
                        val player = Bukkit.getPlayer(it.getPointer(Identity.UUID) ?: return@callback)
                            ?: return@callback

                        player.teleportAsync(spawn.location).thenRun {
                            SurfCoreApi.sendTranslated(player, "spawnsystem.spawn.teleported", "spawn" to spawn.spawnName)
                        }
                    })
            }

            SurfCoreApi.sendTranslated(
                executor,
                "spawnsystem.list.header",
                "count" to spawns.size,
                "spawns" to entries
            )
        }
    }
}
