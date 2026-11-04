package com.dur1al.os10test.domain.model

enum class CctvCategory(val displayName: String) {
    ALL("Todos"),
    CAMERAS("Cámaras"),
    RECORDING("DVR / NVR y Redes"),
    ALARMS("Sistemas de Alarma"),
    SURVEY("Levantamiento Técnico"),
    LEGAL("Normativa y Ley")
}

data class CctvLesson(
    val id: Int,
    val title: String,
    val category: CctvCategory,
    val summary: String,
    val fullContent: String,
    val keyTips: List<String>
)

data class CctvQuizQuestion(
    val id: Int,
    val questionText: String,
    val isTrue: Boolean,
    val explanation: String
)

object CctvRepository {

    val lessons: List<CctvLesson> = listOf(
        CctvLesson(
            id = 1,
            title = "Configuración de Grabadores DVR y NVR (Dahua / Hikvision)",
            category = CctvCategory.RECORDING,
            summary = "P2P Cloud, dirección IP estática, inicialización de HDD WD Purple y compresión H.265+.",
            fullContent = """
                • Configuración de Red: Se debe asignar una IP estática al grabador en la misma subred del router (ej. 192.168.1.108) y configurar DNS públicos (8.8.8.8) para conexión estable a internet.
                • Acceso Remoto P2P (DMSS / Hik-Connect): Permite enlazar el grabador al smartphone mediante escaneo de código QR sin necesidad de abrir puertos en el router.
                • Discos Duros de Videovigilancia: Deben usarse discos de grado surveillance (WD Purple o Seagate SkyHawk) diseñados para escritura continua 24/7.
                • Modos de Grabación e IA (SMD): Activar Detección Inteligente de Movimiento (SMD 2.0 / AcuSense) para filtrar hojas y animales, grabando y notificando únicamente cuando se detecten humanos o vehículos.
            """.trimIndent(),
            keyTips = listOf(
                "Inicializa y formatea el disco duro siempre desde el menú interno del grabador DVR/NVR.",
                "Usa compresión H.265+ o Smart Codec para triplicar los días de grabación disponibles.",
                "Cambia siempre la contraseña por defecto del usuario 'admin' en el primer arranque."
            )
        ),
        CctvLesson(
            id = 2,
            title = "Cámaras Fijas, Domo, Bullet y PTZ con Presets",
            category = CctvCategory.CAMERAS,
            summary = "Estructuras de cámaras, antivandalismo IK10, estanqueidad IP67 y patrullaje PTZ.",
            fullContent = """
                • Cámaras Domo: Estructura semiesférica ideal para interiores. Las versiones antivandálicas IK10 resisten impactos directos de hasta 20 Joules.
                • Cámaras Bullet: Factor de forma cilíndrico altamente visible para disuasión perimetral exterior con certificación IP67 contra agua y Polvo.
                • Cámaras PTZ (Pan-Tilt-Zoom): Incorporan motores de alta precisión para giro de 360°, inclinación y zoom óptico de 20x a 45x.
                • Presets y Tours PTZ: Puntos de memoria guardados en grados que la cámara recorre automáticamente (Tour o Patrullaje) para vigilar múltiples zonas críticas sin intervención humana.
            """.trimIndent(),
            keyTips = listOf(
                "En pasillos bajos o recintos cerrados utiliza cámaras Domo IK10 para prevenir sabotajes.",
                "Configura un tiempo de retorno automático a 'Preset 1' en cámaras PTZ para evitar que queden apuntando al vacío."
            )
        ),
        CctvLesson(
            id = 3,
            title = "Sistemas de Alarma, Sensores y Centrales de Monitoreo",
            category = CctvCategory.ALARMS,
            summary = "Paneles de alarma, sensores PIR, contactos magnéticos y enlaces de Alarma In/Out con CCTV.",
            fullContent = """
                • Paneles de Alarma: Central que procesa zonas normalmente cerradas (NC) o normalmente abiertas (NO). Zonas 24 Horas (Pánico/Fuego) operan incluso con la alarma desactivada.
                • Sensor PIR (Pasivo Infrarrojo): Detecta cambios brutos de radiación térmica en movimiento. Los modelos Doble Tecnología (PIR + Microondas) eliminan falsas alarmas.
                • Contactos Magnéticos: Instalados en marcos de puertas y ventanas; abren el circuito al separarse el imán de la lengüeta Reed Switch.
                • Integración CCTV + Alarma (Relé I/O): Al activarse un sensor de alarma (Alarm In), el NVR puede conmutar una salida de relé (Alarm Out) para encender luces estroboscópicas o mover la cámara PTZ al lugar del evento.
            """.trimIndent(),
            keyTips = listOf(
                "Utiliza sensores PIR con inmunidad a mascotas (Pet Immune) en recintos abiertos o residenciales.",
                "Instala siempre tamper de antisabotaje en cajas de conexión e interconexión de alarmas."
            )
        ),
        CctvLesson(
            id = 4,
            title = "Levantamiento Técnico y Diseño de Proyectos DORI",
            category = CctvCategory.SURVEY,
            summary = "Estándar DORI, selección de lente según distancia, altura de montaje y respaldo de energía UPS.",
            fullContent = """
                • Estándar DORI (IEC 62676-4):
                  - Detección (25 px/m): Saber si hay una persona en la escena.
                  - Observación (62 px/m): Ver características de vestimenta.
                  - Reconocimiento (125 px/m): Determinar con certeza si es una persona conocida.
                  - Identificación (250 px/m): Permitir lectura de patente vehicular o identificación facial inequívoca.
                • Selección de Lente: 2.8mm para cobertura panorámica (102°), 3.6mm/6mm para pasillos y accesos medios, 12mm+ para captura lejana de patentes (LPR).
                • Respaldo de Energía (UPS): Todo sistema CCTV debe respaldarse con UPS de onda senoidal pura para mantener DVR/NVR, cámaras y monitores funcionando ante cortes eléctricos.
            """.trimIndent(),
            keyTips = listOf(
                "Calcula siempre los Pixeles por Metro (PXM) requeridos antes de cotizar la resolución de la cámara.",
                "Dimensiona la UPS para asegurar un tiempo mínimo de autonomía de 30 a 60 minutos."
            )
        ),
        CctvLesson(
            id = 5,
            title = "Redes de Videovigilancia IP y Estándar PoE",
            category = CctvCategory.RECORDING,
            summary = "Switches PoE (802.3af/at), cableado UTP Cat6, protocolo ONVIF y enlaces inalámbricos.",
            fullContent = """
                • Estándar PoE: PoE 802.3af entrega hasta 15.4W por puerto; PoE+ 802.3at entrega hasta 30W (necesario para cámaras PTZ con calefactor e iluminador potente).
                • Cableado Estructurado UTP: Debe usarse cable 100% Cobre Categoría 6 para tramos máximos de 100 metros.
                • Protocolo ONVIF (Profile S / Profile T): Garantiza que una cámara IP de una marca (ej. Dahua) transmita video, audio y movimiento PTZ correctamente a un NVR de otra marca (ej. Hikvision).
            """.trimIndent(),
            keyTips = listOf(
                "Evita el cable CCA (Aluminio revestido en Cobre) para instalaciones PoE, ya que genera alta caída de voltaje.",
                "Verifica siempre la compatibilidad de perfil ONVIF entre cámara e interfaz de red del grabador."
            )
        ),
        CctvLesson(
            id = 6,
            title = "Leyes de Privacidad y Cadena de Custodia de Video (Chile)",
            category = CctvCategory.LEGAL,
            summary = "Ley 19.628 de Datos Personales, prohibición en áreas íntimas y entrega formal a Fiscalía/Policial.",
            fullContent = """
                • Ley N° 19.628 sobre Protección de Datos Personales: El video grabado en recintos privados es confidencial. Está prohibido difundirlo en redes sociales o medios públicos.
                • Zonas de Intimidad Prohibidas: Baños, vestidores, casilleros y áreas de descanso privado jamás pueden tener cámaras de vigilancia.
                • Cadena de Custodia: Las grabaciones solicitadas por Carabineros, PDI o Fiscalía deben exportarse en formato original respaldado con marcas de agua digitales o Hash inviolables, firmando un acta de entrega de evidencia.
            """.trimIndent(),
            keyTips = listOf(
                "Nunca exportes ni compartas imágenes tomadas desde la pantalla del monitor con tu teléfono personal.",
                "Mantiene el acta de entrega de video archivada en la central de monitoreo."
            )
        )
    )

    val quizQuestions: List<CctvQuizQuestion> = listOf(
        CctvQuizQuestion(
            id = 1,
            questionText = "¿El servicio P2P Cloud permite conectar un NVR al smartphone escaneando un código QR sin abrir puertos?",
            isTrue = true,
            explanation = "SÍ. La tecnología Peer-to-Peer establece un túnel seguro cifrado mediante servidores cloud."
        ),
        CctvQuizQuestion(
            id = 2,
            questionText = "¿Los discos duros de PC de escritorio estándar son recomendados para grabar en un NVR 24/7?",
            isTrue = false,
            explanation = "NO. Se deben usar discos de videovigilancia (WD Purple o SkyHawk) diseñados para escritura ininterrumpida."
        ),
        CctvQuizQuestion(
            id = 3,
            questionText = "¿Una zona 24 Horas en un panel de alarma se activa únicamente cuando la alarma está armada?",
            isTrue = false,
            explanation = "NO. Las zonas 24 Horas (ej. Botón de Pánico o Fuego) operan siempre, esté o no armada la alarma."
        ),
        CctvQuizQuestion(
            id = 4,
            questionText = "¿Según el estándar DORI, la identificación facial o de patentes requiere al menos 250 pixeles por metro?",
            isTrue = true,
            explanation = "SÍ. A 250 px/m los detalles faciales y caracteres alfanuméricos son nítidos e indubitables."
        ),
        CctvQuizQuestion(
            id = 5,
            questionText = "¿Las cámaras PTZ requieren PoE+ (802.3at) debido a su mayor consumo de potencia eléctrica?",
            isTrue = true,
            explanation = "SÍ. El motor y los iluminadores infrarrojos de largo alcance demandan más de 15.4W."
        ),
        CctvQuizQuestion(
            id = 6,
            questionText = "¿Es legal publicar un video de cámaras de seguridad en redes sociales para exponer a un sospechoso?",
            isTrue = false,
            explanation = "NO. Publicar grabaciones vulnera la Ley 19.628 de Protección de Datos Personales."
        )
    )
}
