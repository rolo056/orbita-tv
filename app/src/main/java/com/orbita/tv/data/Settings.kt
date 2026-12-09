package com.orbita.tv.data

/** Perfil del servidor Xtream + las palancas de red que arreglan Starlink. */
data class Account(
    val host: String = "",
    val port: Int = 80,
    val https: Boolean = false,
    val username: String = "",
    val password: String = "",
) {
    val base: String get() = "${if (https) "https" else "http"}://${hostParaUrl(host)}:$port"
    val isEmpty: Boolean get() = host.isBlank() || username.isBlank()
}

/**
 * El servidor como va dentro de una direccion web. Una IPv6 va entre corchetes
 * ([2001:470::2]); escrita sin ellos, la direccion queda mal armada. Existe por
 * el puente del VPS por IPv6: con un equipo de Starlink que pierde IPv4, la TV
 * solo llega a internet por IPv6.
 */
fun hostParaUrl(host: String): String =
    if (host.contains(':') && !host.startsWith("[")) "[$host]" else host

/** Orden en que se intenta pedir el canal. Ver StreamVariants. */
enum class VariantOrder { HLS_FIRST, TS_FIRST }

/**
 * Como se acomoda la imagen de un canal en vivo en la pantalla.
 *
 * Hay canales que el proveedor achica y marca como 4:3 aunque la imagen sea la
 * transmision 16:9 entera, aplastada (Canal 5 El Lider: 352x480 anunciado 4:3,
 * medido el 8/12/2026). Respetando lo anunciado quedan franjas a los lados y
 * la gente se ve angosta; llenando la pantalla, como hacen otros
 * reproductores, se ve bien. Las peliculas no usan esto: ahi la proporcion
 * anunciada es la de verdad.
 */
enum class ImagenCanal { LLENAR, ORIGINAL }

enum class BufferPreset(val label: String, val minMs: Int, val maxMs: Int, val startMs: Int, val rebufferMs: Int) {
    NORMAL("Normal", 15_000, 50_000, 1_500, 3_000),
    SATELITE("Satélite", 30_000, 120_000, 2_500, 6_000),
    EXTREMO("Extremo", 45_000, 180_000, 4_000, 10_000),
}

data class NetSettings(
    /** Ignora los registros AAAA. Arregla el caso "IPv6 roto del proveedor". */
    val forceIpv4: Boolean = true,
    /** Resuelve por DNS sobre HTTPS en Cloudflare en vez del DNS del router. */
    val useDoh: Boolean = false,
    /** HTTP/2 sufre bloqueo de cabeza de linea cuando Starlink pierde paquetes. */
    val forceHttp11: Boolean = true,
    val variantOrder: VariantOrder = VariantOrder.HLS_FIRST,
    val buffer: BufferPreset = BufferPreset.SATELITE,
    /** Muchos paneles responden distinto segun el User-Agent que ven. */
    val userAgent: String = DEFAULT_UA,
    /** Segundos sin avanzar la posicion antes de forzar reconexión. */
    val stallSeconds: Int = 8,
    /** Segundos en búfer vacío antes de forzar reconexión. */
    val bufferingSeconds: Int = 15,
    /** Consultar la IP pública en el diagnóstico (llamada a un tercero). */
    val allowIpLookup: Boolean = false,
) {
    companion object {
        const val DEFAULT_UA = "VLC/3.0.20 LibVLC/3.0.20"
    }
}

data class AppSettings(
    val account: Account = Account(),
    val net: NetSettings = NetSettings(),
    val lastChannelId: Int = -1,
    /** De donde se lee la apariencia. Ver Skin y SkinSource. */
    val skinUrl: String = DEFAULT_SKIN_URL,
    /**
     * Modo diseno: consulta el tema cada pocos segundos en vez de una sola vez
     * al abrir, para poder trabajar la apariencia viendo el televisor cambiar.
     * Apagado en uso normal: no tiene sentido pedir el tema cada 3 segundos
     * durante horas de television.
     */
    val liveDesign: Boolean = false,
    /** Ids de canal marcados como favoritos. */
    val favorites: Set<Int> = emptySet(),
    /** Ver [ImagenCanal]. Por defecto llena la pantalla, como otros reproductores. */
    val imagenCanal: ImagenCanal = ImagenCanal.LLENAR,
) {
    companion object {
        /**
         * Por omision, el tema del repositorio. Sirve sin montar nada, aunque la
         * cache de raw.githubusercontent tarda unos minutos en propagar; para
         * iterar diseno conviene apuntar a un servidor propio.
         */
        const val DEFAULT_SKIN_URL =
            "https://raw.githubusercontent.com/rolo056/orbita-tv/main/tema.json"
    }
}
