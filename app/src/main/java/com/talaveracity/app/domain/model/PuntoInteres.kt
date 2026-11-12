package com.talaveracity.app.domain.model

import androidx.compose.runtime.Immutable
import com.talaveracity.app.R

/**
 * Coordenada geográfica independiente de SDK externos para la capa de dominio.
 */
@Immutable
data class CoordenadaGeo(
    val latitude: Double,
    val longitude: Double
)

/**
 * Demarcaciones territoriales de Talavera de la Reina y sus tres comarcas históricas.
 */
enum class ZonaGuia(
    val label: String,
    val emoji: String = "",
    val centerCoords: CoordenadaGeo,
    val defaultZoom: Double
) {
    TODAS("Todas", "", CoordenadaGeo(39.9583, -4.8322), 10.5),
    SIERRA_SAN_VICENTE("Sierra de San Vicente", "", CoordenadaGeo(40.1150, -4.7750), 11.2),
    LA_JARA("La Jara", "", CoordenadaGeo(39.8150, -4.9500), 10.7),
    CAMPANA_OROPESA("Campana de Oropesa", "", CoordenadaGeo(39.9180, -5.1800), 11.4),
    TALAVERA_CIUDAD("Talavera Ciudad", "", CoordenadaGeo(39.9588, -4.8310), 14.5)
}

/**
 * Puntos de Interés y Rutas de Talavera de la Reina y sus Comarcas
 * (Sierra de San Vicente, La Jara y Campana de Oropesa).
 */
enum class PuntoInteres(
    val id: String,
    val titulo: String,
    val descripcion: String,
    val coords: CoordenadaGeo,
    val narrador: String,
    val municipio: String = "Talavera de la Reina",
    val zona: ZonaGuia = ZonaGuia.TALAVERA_CIUDAD,
    val duracionRuta: String = "45 min",
    val dificultad: String = "Paseo fácil",
    val imageUrl: String = "https://images.unsplash.com/photo-1543783207-ec64e4d95325?auto=format&fit=crop&w=900&q=80",
    val radioMetros: Double = 100.0,
    val imageRes: Int = R.drawable.bg_talavera_tajo_sunset
) {
    // 1. Sierra de San Vicente (Naturaleza, Castillos y Miradores)
    SendaViriatoBayuela(
        id = "poi_bayuela",
        titulo = "Senda de Viriato y Castillo de Bayuela",
        descripcion = "Ruta entre berrocales graníticos, verracos vetones y la torre medieval de Castillo de Bayuela con vistas panorámicas al valle del Tiétar y del Tajo.",
        coords = CoordenadaGeo(40.1072, -4.6853),
        narrador = "Guía de Montaña de San Vicente",
        municipio = "Castillo de Bayuela",
        zona = ZonaGuia.SIERRA_SAN_VICENTE,
        duracionRuta = "2h 30m",
        dificultad = "Dificultad media",
        imageUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?auto=format&fit=crop&w=900&q=80",
        imageRes = R.drawable.comarca_sierra_san_vicente
    ),
    PielagoSanVicente(
        id = "poi_pielago",
        titulo = "El Piélago y Castañar de San Vicente",
        descripcion = "Paraje natural protegido a más de 1.100 metros de altitud, con castaños centenarios, pozos de nieve históricos y el antiguo convento carmelita.",
        coords = CoordenadaGeo(40.1583, -4.7869),
        narrador = "Guardabosques de San Vicente",
        municipio = "El Real de San Vicente / Navamorcuende",
        zona = ZonaGuia.SIERRA_SAN_VICENTE,
        duracionRuta = "3h 00m",
        dificultad = "Senderismo moderado",
        imageUrl = "https://images.unsplash.com/photo-1448375240586-882707db888b?auto=format&fit=crop&w=900&q=80",
        imageRes = R.drawable.poi_pielago
    ),
    CumbreSanVicente(
        id = "poi_cerro_san_vicente",
        titulo = "Castillo y Cueva de San Vicente",
        descripcion = "El balcón más alto de la comarca (1.321 m). Conserva restos de fortaleza templaria y ermita rupestre con vistas a la Sierra de Gredos.",
        coords = CoordenadaGeo(40.1419, -4.7436),
        narrador = "Cronista Serrano",
        municipio = "Hinojosa de San Vicente",
        zona = ZonaGuia.SIERRA_SAN_VICENTE,
        duracionRuta = "2h 15m",
        dificultad = "Dificultad media",
        imageUrl = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=900&q=80",
        imageRes = R.drawable.poi_cumbre_san_vicente
    ),
    EmbalseCazalegas(
        id = "poi_cazalegas",
        titulo = "Embalse y Senda Fluvial de Cazalegas",
        descripcion = "Gran espejo de agua a los pies de la Sierra de San Vicente. Ideal para paseos junto al Alberche, piragüismo y observación de aves al atardecer.",
        coords = CoordenadaGeo(40.0075, -4.7258),
        narrador = "Guía Ambiental de la Comarca",
        municipio = "Cazalegas",
        zona = ZonaGuia.SIERRA_SAN_VICENTE,
        duracionRuta = "1h 30m",
        dificultad = "Paseo llano",
        imageUrl = "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=900&q=80",
        imageRes = R.drawable.poi_cazalegas
    ),

    // 2. Comarca de La Jara (Vía Verde, Alfarería y Arqueología)
    ViaVerdeJara(
        id = "poi_jara",
        titulo = "Vía Verde de la Jara y Viaducto de Azután",
        descripcion = "Ruta ecoturística de 52 km sobre el antiguo trazado ferroviario entre viaductos monumentales sobre el Tajo, túneles y monte mediterráneo.",
        coords = CoordenadaGeo(39.8872, -4.9754),
        narrador = "Caminante de La Jara",
        municipio = "Calera y Chozas / Aldeanueva de Barbarroya",
        zona = ZonaGuia.LA_JARA,
        duracionRuta = "3h 30m",
        dificultad = "Cicloturismo / Senderismo",
        imageUrl = "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=900&q=80",
        imageRes = R.drawable.comarca_la_jara
    ),
    PuenteArzobispoCeramica(
        id = "poi_puente_arzobispo",
        titulo = "El Puente del Arzobispo y Alfarería UNESCO",
        descripcion = "Conjunto histórico con puente gótico sobre el Tajo y talleres tradicionales de cerámica verde esmeralda declarada Patrimonio Inmaterial por la UNESCO.",
        coords = CoordenadaGeo(39.8025, -5.1719),
        narrador = "Maestro Alfarero del Puente",
        municipio = "El Puente del Arzobispo",
        zona = ZonaGuia.LA_JARA,
        duracionRuta = "1h 30m",
        dificultad = "Ruta cultural",
        imageUrl = "https://images.unsplash.com/photo-1565193566173-7a0ee3dbe261?auto=format&fit=crop&w=900&q=80",
        imageRes = R.drawable.poi_puente_arzobispo
    ),
    CiudadVascos(
        id = "poi_ciudad_vascos",
        titulo = "Yacimiento Andalusí de Ciudad de Vascos",
        descripcion = "Antigua medina fortificada de los siglos IX al XI enclavada en un paisaje granítico salvaje junto al río Huso, con murallas y alcazaba conservadas.",
        coords = CoordenadaGeo(39.7578, -5.0869),
        narrador = "Arqueóloga de La Jara",
        municipio = "Navalmoralejo",
        zona = ZonaGuia.LA_JARA,
        duracionRuta = "2h 00m",
        dificultad = "Senderismo arqueológico",
        imageUrl = "https://images.unsplash.com/photo-1533105079780-92b9be482077?auto=format&fit=crop&w=900&q=80",
        imageRes = R.drawable.poi_ciudad_vascos
    ),
    MicroreservaGargantaJara(
        id = "poi_rio_jara",
        titulo = "Riberas del Río Gévalo y Pizarral Jareño",
        descripcion = "Sendero natural entre jarales, molinos hidráulicos tradicionales y aguas cristalinas en el corazón verde de La Jara.",
        coords = CoordenadaGeo(39.6850, -4.8720),
        narrador = "Naturalista de los Montes",
        municipio = "Robledo del Mazo / Belvís de la Jara",
        zona = ZonaGuia.LA_JARA,
        duracionRuta = "2h 00m",
        dificultad = "Senderismo suave",
        imageUrl = "https://images.unsplash.com/photo-1441974231531-c6227db76b6e?auto=format&fit=crop&w=900&q=80",
        imageRes = R.drawable.poi_garganta_jara
    ),

    // 3. Campana de Oropesa (Castillos Medievales, Bordados y Dehesa)
    CastilloOropesa(
        id = "poi_oropesa",
        titulo = "Castillo Condal y Villa Medieval de Oropesa",
        descripcion = "Imponente fortaleza de los siglos XII y XV de los Álvarez de Toledo, con torre del homenaje y vistas abiertas hacia la Sierra de Gredos.",
        coords = CoordenadaGeo(39.9192, -5.1741),
        narrador = "Alcaide del Condado de Oropesa",
        municipio = "Oropesa",
        zona = ZonaGuia.CAMPANA_OROPESA,
        duracionRuta = "1h 45m",
        dificultad = "Visita patrimonial",
        imageUrl = "https://images.unsplash.com/photo-1533154683836-84ea7a0bc310?auto=format&fit=crop&w=900&q=80",
        imageRes = R.drawable.comarca_campana_oropesa
    ),
    LagarteraBordados(
        id = "poi_lagartera",
        titulo = "Museo Marcial Moreno y Bordados de Lagartera",
        descripcion = "Recorrido por las casas-taller y el museo etnográfico de Lagartera, donde perdura el arte centenario del bordado popular y los trajes de vistas.",
        coords = CoordenadaGeo(39.9114, -5.2017),
        narrador = "Maestra Bordadora",
        municipio = "Lagartera",
        zona = ZonaGuia.CAMPANA_OROPESA,
        duracionRuta = "1h 15m",
        dificultad = "Ruta cultural",
        imageUrl = "https://images.unsplash.com/photo-1582555172866-f73bb12a2ab3?auto=format&fit=crop&w=900&q=80",
        imageRes = R.drawable.poi_lagartera_bordados
    ),
    DehesaOropesa(
        id = "poi_dehesa_oropesa",
        titulo = "Ruta de las Dehesas y Encinares de Oropesa",
        descripcion = "Caminos reales entre encinas centenarias, atalayas ganaderas y humedales de invernada de grullas en la llanura de la Campana de Oropesa.",
        coords = CoordenadaGeo(39.9480, -5.1420),
        narrador = "Guía Ornitológico",
        municipio = "Oropesa / Caleruela",
        zona = ZonaGuia.CAMPANA_OROPESA,
        duracionRuta = "2h 15m",
        dificultad = "Paseo natural",
        imageUrl = "https://images.unsplash.com/photo-1500382017468-9049fed747ef?auto=format&fit=crop&w=900&q=80",
        imageRes = R.drawable.poi_dehesa_oropesa
    ),

    // 4. Talavera de la Reina Ciudad (Patrimonio, Cerámica UNESCO y Ribera del Tajo)
    PuenteViejo(
        id = "poi_puente",
        titulo = "Puente Viejo (Romano-Medieval)",
        descripcion = "El puente más antiguo sobre el río Tajo en Talavera, de origen romano y reconstrucción medieval, punto de partida del paseo fluvial.",
        coords = CoordenadaGeo(39.9575, -4.8315),
        narrador = "Anselmo, el Pescador del Tajo",
        municipio = "Talavera de la Reina",
        zona = ZonaGuia.TALAVERA_CIUDAD,
        duracionRuta = "40 min",
        dificultad = "Paseo urbano",
        imageUrl = "https://images.unsplash.com/photo-1543783207-ec64e4d95325?auto=format&fit=crop&w=900&q=80",
        imageRes = R.drawable.bg_talavera_tajo_sunset
    ),
    CeramicaAzul(
        id = "poi_museo",
        titulo = "Museo de Cerámica Ruiz de Luna",
        descripcion = "Sede principal del patrimonio cerámico UNESCO de la ciudad, ubicado en el antiguo convento de San Agustín con piezas de los siglos XVI al XX.",
        coords = CoordenadaGeo(39.9588, -4.8335),
        narrador = "Juan Ruiz de Luna",
        municipio = "Talavera de la Reina",
        zona = ZonaGuia.TALAVERA_CIUDAD,
        duracionRuta = "1h 15m",
        dificultad = "Visita interior",
        imageUrl = "https://images.unsplash.com/photo-1578749556568-bc2c40e68b61?auto=format&fit=crop&w=900&q=80",
        imageRes = R.drawable.poi_museo_ruiz_luna
    ),
    Basilica(
        id = "poi_basilica",
        titulo = "Basílica de Nuestra Señora del Prado",
        descripcion = "Conocida como la 'Capilla Sixtina de la cerámica' por sus extraordinarios retablos y zócalos de azulejería renacentista y barroca.",
        coords = CoordenadaGeo(39.9632, -4.8256),
        narrador = "Fray Gabriel de Talavera",
        municipio = "Talavera de la Reina",
        zona = ZonaGuia.TALAVERA_CIUDAD,
        duracionRuta = "50 min",
        dificultad = "Paseo en jardines",
        imageUrl = "https://images.unsplash.com/photo-1548625361-16800b321887?auto=format&fit=crop&w=900&q=80",
        imageRes = R.drawable.poi_basilica_prado
    ),
    TorreAlbarrana(
        id = "poi_torres",
        titulo = "Recinto Amurallado y Torres Albarranas",
        descripcion = "Conjunto defensivo hispanomusulmán y cristiano de los siglos X al XIII en la calle Carnicerías y Corredera del Cristo.",
        coords = CoordenadaGeo(39.9579, -4.8341),
        narrador = "Capitán de la Guardia Medieval",
        municipio = "Talavera de la Reina",
        zona = ZonaGuia.TALAVERA_CIUDAD,
        duracionRuta = "45 min",
        dificultad = "Paseo histórico",
        imageUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?auto=format&fit=crop&w=900&q=80",
        imageRes = R.drawable.poi_torres_albarranas
    ),
    PlazaPan(
        id = "poi_plaza",
        titulo = "Plaza del Pan y Colegiata de Santa María",
        descripcion = "Corazón monumental del casco antiguo con la Colegiata gótico-mudéjar y su rosetón flamígero frente a los palacios consistoriales.",
        coords = CoordenadaGeo(39.9583, -4.8322),
        narrador = "El Cronista de la Villa",
        municipio = "Talavera de la Reina",
        zona = ZonaGuia.TALAVERA_CIUDAD,
        duracionRuta = "40 min",
        dificultad = "Paseo urbano",
        imageUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?auto=format&fit=crop&w=900&q=80",
        imageRes = R.drawable.poi_plaza_del_pan
    ),
    MuralesCeramicos(
        id = "poi_murales",
        titulo = "Ruta de los Grandes Murales Cerámicos",
        descripcion = "Museo al aire libre único en Europa con once grandes murales de azulejo artesanal repartidos por la ribera, Ronda del Cañillo y el casco histórico.",
        coords = CoordenadaGeo(39.9598, -4.8280),
        narrador = "Maestro Alfarero Contemporáneo",
        municipio = "Talavera de la Reina",
        zona = ZonaGuia.TALAVERA_CIUDAD,
        duracionRuta = "1h 30m",
        dificultad = "Paseo urbano llano",
        imageUrl = "https://images.unsplash.com/photo-1565193566173-7a0ee3dbe261?auto=format&fit=crop&w=900&q=80",
        imageRes = R.drawable.poi_murales_ceramicos
    ),
    PuenteReinaSofia(
        id = "poi_puente_hierro",
        titulo = "Puente Reina Sofía y Senda de la Isla Grande",
        descripcion = "El histórico Puente de Hierro de 1908 junto al corredor fluvial del río Tajo, ideal para caminar y observar garzas y cigüeñas.",
        coords = CoordenadaGeo(39.9565, -4.8272),
        narrador = "Ingeniero de Caminos del Tajo",
        municipio = "Talavera de la Reina",
        zona = ZonaGuia.TALAVERA_CIUDAD,
        duracionRuta = "1h 00m",
        dificultad = "Paseo fluvial",
        imageUrl = "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=900&q=80",
        imageRes = R.drawable.poi_puente_hierro
    )
}
