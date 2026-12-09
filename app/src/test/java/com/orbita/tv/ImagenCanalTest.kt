package com.orbita.tv

import androidx.media3.ui.AspectRatioFrameLayout
import com.orbita.tv.data.AppSettings
import com.orbita.tv.data.ImagenCanal
import com.orbita.tv.ui.modoDeImagen
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Canal 5 El Lider llega 352x480 marcado 4:3 aunque es la imagen 16:9 aplastada.
 * Otros reproductores la estiran a toda la pantalla; la app tiene que hacer lo
 * mismo por defecto, y dejar volver a la proporcion anunciada desde Ajustes.
 */
class ImagenCanalTest {

    @Test
    fun `por defecto los canales llenan la pantalla`() {
        assertEquals(ImagenCanal.LLENAR, AppSettings().imagenCanal)
        assertEquals(AspectRatioFrameLayout.RESIZE_MODE_FILL, modoDeImagen(AppSettings().imagenCanal))
    }

    @Test
    fun `proporcion original respeta la forma que anuncia el canal`() {
        assertEquals(AspectRatioFrameLayout.RESIZE_MODE_FIT, modoDeImagen(ImagenCanal.ORIGINAL))
    }
}
