package dev.slne.surf.spawn.command

import dev.jorel.commandapi.kotlindsl.commandTree
import dev.jorel.commandapi.kotlindsl.getValue
import dev.jorel.commandapi.kotlindsl.playerExecutor
import dev.slne.surf.core.api.SurfCoreApi
import dev.slne.surf.spawn.command.argument.spawnArgument
import dev.slne.surf.spawn.config.SingleSpawnConfig
import dev.slne.surf.spawn.permission.PermissionRegistry
import dev.slne.surf.spawn.service.spawnService

fun spawnCommand() = commandTree("spawn") {
    withPermission(PermissionRegistry.COMMAND_SPAWN)

    playerExecutor { player, _ ->
        player.teleportAsync(spawnService.getNearestSpawnLocation(player.location)).thenRun {
            SurfCoreApi.sendTranslated(player, "spawnsystem.spawn.teleported-nearest")
        }
    }

    spawnArgument("spawn") {
        withPermission(PermissionRegistry.COMMAND_SPAWN_SELECT)
        playerExecutor { player, args ->
            val spawn: SingleSpawnConfig by args

            player.teleportAsync(spawn.location).thenRun {
                SurfCoreApi.sendTranslated(player, "spawnsystem.spawn.teleported", "spawn" to spawn.spawnName)
            }
        }
    }
}
