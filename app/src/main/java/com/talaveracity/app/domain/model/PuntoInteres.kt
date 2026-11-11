package com.talaveracity.app.domain.model

import androidx.compose.runtime.Immutable

/**
 * Coordenada geográfica independiente de SDK externos para la capa de dominio.
 */
@Immutable
data class CoordenadaGeo(
    val latitude: Double,
    val longitude: Double
)

/**
 * Zonas de la Guía Turística e Informativa de Talavera y su Comarca.
 */
enum class ZonaGuia(
    val label: String,
    val emoji: String,
    val centerCoords: CoordenadaGeo,
    val defaultZoom: Double
) {
    TODAS("Todas", "🔥", CoordenadaGeo(39.9583, -4.8322), 11.3),
    TALAVERA_CIUDAD("Talavera", "🏙️", CoordenadaGeo(39.9588, -4.8310), 14.5),
    COMARCA_ESCAPADAS("Comarca", "🌄", CoordenadaGeo(39.9550, -4.9600), 10.5),
    NATURALEZA_TAJO("Naturaleza", "🌿", CoordenadaGeo(40.0100, -4.8500), 10.8)
}

/**
 * Puntos de Interés de Talavera de la Reina y su Comarca (Tierras de Talavera: Sierra de San Vicente,
 * La Jara y Campana de Oropesa).
 */
enum class PuntoInteres(
    val id: String,
    val titulo: String,
    val descripcion: String,
    val coords: CoordenadaGeo,
    val narrador: String,
    val municipio: String = "Talavera de la Reina",
    val zona: ZonaGuia = ZonaGuia.TALAVERA_CIUDAD,
    val radioMetros: Double = 100.0
) {
    // Talavera de la Reina (Patrimonio e Historia)
    PuenteViejo(
        id = "poi_puente",
        titulo = "Puente Viejo (Romano)",
        descripcion = "Este puente romano-medieval sobre el río Tajo es el testigo más antiguo de Talavera, uniendo las dos orillas y el camino histórico de la cerámica.",
        coords = CoordenadaGeo(39.9575, -4.8315),
        narrador = "Anselmo, el Pescador del Tajo",
        municipio = "Talavera de la Reina",
        zona = ZonaGuia.TALAVERA_CIUDAD
    ),
    CeramicaAzul(
        id = "poi_museo",
        titulo = "Museo Ruiz de Luna",
        descripcion = "Sede del patrimonio cerámico UNESCO más importante de la ciudad. Antiguo convento de los Agustinos Recoletos que alberga siglos de arte alfarero.",
        coords = CoordenadaGeo(39.9588, -4.8335),
        narrador = "Juan Ruiz de Luna",
        municipio = "Talavera de la Reina",
        zona = ZonaGuia.TALAVERA_CIUDAD
    ),
    Basilica(
        id = "poi_basilica",
        titulo = "Basílica de Nuestra Señora del Prado",
        descripcion = "Conocida como la 'Capilla Sixtina de la cerámica' por sus impresionantes paneles y frisos de azulejos de los siglos XVI al XX.",
        coords = CoordenadaGeo(39.9632, -4.8256),
        narrador = "Fray Gabriel de Talavera",
        municipio = "Talavera de la Reina",
        zona = ZonaGuia.TALAVERA_CIUDAD
    ),
    TorreAlbarrana(
        id = "poi_torres",
        titulo = "Murallas y Torres Albarranas",
        descripcion = "Majestuosas torres y murallas de defensa del siglo XIII. Son el emblema de la resistencia histórica y del casco medieval de Talavera.",
        coords = CoordenadaGeo(39.9579, -4.8341),
        narrador = "Capitán de la Guardia Medieval",
        municipio = "Talavera de la Reina",
        zona = ZonaGuia.TALAVERA_CIUDAD
    ),
    PlazaPan(
        id = "poi_plaza",
        titulo = "Plaza del Pan y Colegial",
        descripcion = "El corazón histórico y administrativo de la ciudad antigua, rodeada del Ayuntamiento, la Colegiata de Santa María y fuentes de cerámica.",
        coords = CoordenadaGeo(39.9583, -4.8322),
        narrador = "El Cronista de la Villa",
        municipio = "Talavera de la Reina",
        zona = ZonaGuia.TALAVERA_CIUDAD
    ),

    // Tierras de Talavera y Comarca (Naturaleza, Embalses y Castillos)
    EmbalseCazalegas(
        id = "poi_cazalegas",
        titulo = "Embalse de Cazalegas",
        descripcion = "Gran espejo de agua a los pies de la Sierra de San Vicente. Centro de ocio náutico, piragüismo, senderismo y atardeceres frente al Tajo y Alberche.",
        coords = CoordenadaGeo(40.0075, -4.7258),
        narrador = "Guía Ambiental de la Comarca",
        municipio = "Cazalegas",
        zona = ZonaGuia.COMARCA_ESCAPADAS
    ),
    CastilloOropesa(
        id = "poi_oropesa",
        titulo = "Castillo Condal de Oropesa",
        descripcion = "Imponente fortaleza medieval del siglo XII con vistas privilegiadas a la Campana de Oropesa y Gredos. Símbolo del poder señorial de la comarca.",
        coords = CoordenadaGeo(39.9192, -5.1741),
        narrador = "Alcaide del Condado de Oropesa",
        municipio = "Oropesa",
        zona = ZonaGuia.COMARCA_ESCAPADAS
    ),
    PielagoSanVicente(
        id = "poi_pielago",
        titulo = "El Piélago y Sierra de San Vicente",
        descripcion = "Paraje natural protegido a más de 1.100 metros de altitud, con castaños milenarios, pozos de nieve y rutas de montaña entre Navamorcuende y El Real.",
        coords = CoordenadaGeo(40.1583, -4.7869),
        narrador = "Guardabosques de San Vicente",
        municipio = "Navamorcuende / El Real de San Vicente",
        zona = ZonaGuia.NATURALEZA_TAJO
    ),
    ViaVerdeJara(
        id = "poi_jara",
        titulo = "Vía Verde de la Jara",
        descripcion = "Ruta ecoturística de 52 km que recorre la comarca de La Jara siguiendo el antiguo trazado ferroviario entre viaductos, túneles y bosque mediterráneo.",
        coords = CoordenadaGeo(39.8872, -4.9754),
        narrador = "Caminante de La Jara",
        municipio = "Calera y Chozas / Aldeanueva de Barbarroya",
        zona = ZonaGuia.NATURALEZA_TAJO
    ),
    LagarteraBordados(
        id = "poi_lagartera",
        titulo = "Lagartera y sus Bordados",
        descripcion = "Cuna del bordado tradicional y trajes típicos reconocidos internacionalmente, ricas tradiciones vivas en la Campana de Oropesa.",
        coords = CoordenadaGeo(39.9114, -5.2017),
        narrador = "Maestra Bordadora",
        municipio = "Lagartera",
        zona = ZonaGuia.COMARCA_ESCAPADAS
    ),
    MuralesCeramicos(
        id = "poi_murales",
        titulo = "Ruta de los Murales Cerámicos",
        descripcion = "Museo al aire libre único en Europa: grandes murales de azulejo creados por maestros ceramistas que narran la historia del Tajo, Las Mondas y los oficios.",
        coords = CoordenadaGeo(39.9598, -4.8280),
        narrador = "Maestro Alfarero Contemporáneo",
        municipio = "Talavera de la Reina",
        zona = ZonaGuia.TALAVERA_CIUDAD
    ),
    PuenteReinaSofia(
        id = "poi_puente_hierro",
        titulo = "Puente Reina Sofía e Isla Grande",
        descripcion = "El emblemático Puente de Hierro de 1908 junto al parque fluvial de la Isla Grande, pulmón verde de paseos y avistamiento de aves sobre el río Tajo.",
        coords = CoordenadaGeo(39.9565, -4.8272),
        narrador = "Ingeniero de Caminos del Tajo",
        municipio = "Talavera de la Reina",
        zona = ZonaGuia.NATURALEZA_TAJO
    ),
    TeatrosHistoricos(
        id = "poi_teatros",
        titulo = "Teatros Victoria y Palenque",
        descripcion = "Epicentro escénico de Talavera: desde la joya modernista del Teatro Victoria (1912) hasta el antiguo templo jesuita del siglo XVIII hoy Teatro Palenque.",
        coords = CoordenadaGeo(39.9591, -4.8318),
        narrador = "Directora de Escena Local",
        municipio = "Talavera de la Reina",
        zona = ZonaGuia.TALAVERA_CIUDAD
    )
}
