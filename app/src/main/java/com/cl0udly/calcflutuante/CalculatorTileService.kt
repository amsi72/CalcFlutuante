package com.cl0udly.calcflutuante

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class CalculatorTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        syncTileState()
    }

    override fun onClick() {
        super.onClick()
        FloatingCalculatorService.toggle(this)
        syncTileState()
    }

    private fun syncTileState() {
        val tile = qsTile ?: return
        val active = FloatingCalculatorService.isRunning
        tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = if (active) "Ativa" else "Inativa"
        }
        tile.updateTile()
    }
}
