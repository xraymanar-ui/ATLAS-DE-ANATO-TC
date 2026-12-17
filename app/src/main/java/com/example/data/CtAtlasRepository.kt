package com.example.data

import com.example.R
import com.example.model.AnatomicalPin
import com.example.model.CtPlane
import com.example.model.CtRegionStudy
import com.example.model.CtSlice
import com.example.model.HounsfieldEntry
import com.example.model.QuizQuestion
import com.example.model.WindowPreset

object CtAtlasRepository {

    val studies: List<CtRegionStudy> = listOf(
        CtRegionStudy(
            id = "craneo",
            title = "Cráneo y Encéfalo",
            subtitle = "Neuroanatomía sin contraste · Ventana parénquima y ósea",
            badge = "NEURO",
            clinicalContext = "Estudio multiplanar básico para evaluar simetría ventricular, ganglios de la base, tronco encefálico, fosa posterior y senos paranasales.",
            slices = mapOf(
                CtPlane.AXIAL to CtSlice(
                    id = "craneo_axial",
                    plane = CtPlane.AXIAL,
                    drawableResId = R.drawable.img_ct_brain_axial_1797525706880,
                    sliceLevelLabel = "Corte axial a nivel de ganglios basales y astas frontales",
                    recommendedWindow = WindowPreset.CEREBRO,
                    pins = listOf(
                        AnatomicalPin(
                            id = "ca_1",
                            number = 1,
                            xFraction = 0.50f,
                            yFraction = 0.09f,
                            name = "Tabla ósea frontal (Calota)",
                            hounsfieldRange = "+800 a +1200 UH",
                            description = "Hueso cortical hiperdenso que rodea el parénquima cerebral.",
                            teachingPearl = "Siempre revisá la ventana ósea ante trauma: las fracturas lineales pueden pasar desapercibidas en ventana cerebro.",
                            pinColorHex = 0xFF22D3EE
                        ),
                        AnatomicalPin(
                            id = "ca_2",
                            number = 2,
                            xFraction = 0.44f,
                            yFraction = 0.31f,
                            name = "Asta frontal del ventrículo lateral",
                            hounsfieldRange = "0 a +15 UH",
                            description = "Cavidad hipodensa con líquido cefalorraquídeo (LCR), simétrica a ambos lados del septum pellucidum.",
                            teachingPearl = "El colapso o desplazamiento de un asta frontal es signo clave de efecto de masa ipsilateral.",
                            pinColorHex = 0xFF38BDF8
                        ),
                        AnatomicalPin(
                            id = "ca_3",
                            number = 3,
                            xFraction = 0.62f,
                            yFraction = 0.42f,
                            name = "Núcleo lenticular (Putamen / Globo pálido)",
                            hounsfieldRange = "+35 a +42 UH",
                            description = "Sustancia gris profunda lateral a la cápsula interna, levemente más densa que la sustancia blanca.",
                            teachingPearl = "Su borramiento precoz ('signo de la cinta insular/lenticular') orienta a ACV isquémico agudo de la ACM.",
                            pinColorHex = 0xFFF59E0B
                        ),
                        AnatomicalPin(
                            id = "ca_4",
                            number = 4,
                            xFraction = 0.45f,
                            yFraction = 0.51f,
                            name = "Tálamo",
                            hounsfieldRange = "+34 a +40 UH",
                            description = "Estructura ovoidea de sustancia gris que flanquea el tercer ventrículo.",
                            teachingPearl = "Irrigado por arterias perforantes posteriores; sitio clásico de hematomas hipertensivos.",
                            pinColorHex = 0xFF10B981
                        ),
                        AnatomicalPin(
                            id = "ca_5",
                            number = 5,
                            xFraction = 0.50f,
                            yFraction = 0.56f,
                            name = "Tercer ventrículo",
                            hounsfieldRange = "0 a +15 UH",
                            description = "Hendidura hipodensa estrictamente en la línea media entre ambos tálamos.",
                            teachingPearl = "Debe permanecer centrado; su desviación permite cuantificar el desvío de línea media.",
                            pinColorHex = 0xFFA78BFA
                        ),
                        AnatomicalPin(
                            id = "ca_6",
                            number = 6,
                            xFraction = 0.38f,
                            yFraction = 0.68f,
                            name = "Plexo coroideo calcificado (Atrio)",
                            hounsfieldRange = "+120 a +400 UH",
                            description = "Foco hiperdenso fisiológico dentro del atrio del ventrículo lateral.",
                            teachingPearl = "Es una calcificación normal en adultos; no confundir con hemorragia intraventricular.",
                            pinColorHex = 0xFFF43F5E
                        ),
                        AnatomicalPin(
                            id = "ca_7",
                            number = 7,
                            xFraction = 0.74f,
                            yFraction = 0.55f,
                            name = "Cisura lateral (de Silvio)",
                            hounsfieldRange = "0 a +15 UH",
                            description = "Surco profundo con LCR que separa el lóbulo frontal/parietal del lóbulo temporal.",
                            teachingPearl = "En trauma o ruptura aneurismática, la hiperdensidad aquí indica hemorragia subaracnoidea.",
                            pinColorHex = 0xFF22D3EE
                        )
                    )
                ),
                CtPlane.CORONAL to CtSlice(
                    id = "craneo_coronal",
                    plane = CtPlane.CORONAL,
                    drawableResId = R.drawable.img_ct_brain_coronal_1797525707561,
                    sliceLevelLabel = "Reconstrucción coronal a nivel de silla turca y senos paranasales",
                    recommendedWindow = WindowPreset.CEREBRO,
                    pins = listOf(
                        AnatomicalPin(
                            id = "cc_1",
                            number = 1,
                            xFraction = 0.50f,
                            yFraction = 0.13f,
                            name = "Bóveda craneal (Hueso parietal)",
                            hounsfieldRange = "+900 a +1300 UH",
                            description = "Díploe y tablas corticales formando el techo craneano.",
                            teachingPearl = "El plano coronal es excelente para valorar fracturas del techo orbitario y base de cráneo.",
                            pinColorHex = 0xFF22D3EE
                        ),
                        AnatomicalPin(
                            id = "cc_2",
                            number = 2,
                            xFraction = 0.50f,
                            yFraction = 0.24f,
                            name = "Hoz del cerebro (Falx cerebri)",
                            hounsfieldRange = "+45 a +70 UH",
                            description = "Pliegue dural vertical en la fisura interhemisférica.",
                            teachingPearl = "Puede calcificarse normalmente con la edad; un hematoma subdural interhemisférico se adosa a ella sin cruzarla.",
                            pinColorHex = 0xFFF59E0B
                        ),
                        AnatomicalPin(
                            id = "cc_3",
                            number = 3,
                            xFraction = 0.45f,
                            yFraction = 0.35f,
                            name = "Cuerpo del ventrículo lateral",
                            hounsfieldRange = "0 a +15 UH",
                            description = "Cavidades simétricas en herradura llenas de LCR debajo del cuerpo calloso.",
                            teachingPearl = "La vista coronal muestra al instante asimetrías verticales o herniaciones subfalcinas.",
                            pinColorHex = 0xFF38BDF8
                        ),
                        AnatomicalPin(
                            id = "cc_4",
                            number = 4,
                            xFraction = 0.71f,
                            yFraction = 0.52f,
                            name = "Lóbulo temporal izquierdo",
                            hounsfieldRange = "+32 a +38 UH",
                            description = "Parénquima alojado en la fosa craneal media sobre el peñasco.",
                            teachingPearl = "Zona susceptible a artefactos de endurecimiento del haz por la densidad del hueso temporal.",
                            pinColorHex = 0xFF10B981
                        ),
                        AnatomicalPin(
                            id = "cc_5",
                            number = 5,
                            xFraction = 0.50f,
                            yFraction = 0.64f,
                            name = "Seno esfenoidal",
                            hounsfieldRange = "-950 a -1000 UH",
                            description = "Cavidad aérea central hipodensa inmediatamente debajo de la silla turca.",
                            teachingPearl = "Un nivel hidroaéreo aquí tras trauma craneal sugiere fractura de base de cráneo.",
                            pinColorHex = 0xFFA78BFA
                        ),
                        AnatomicalPin(
                            id = "cc_6",
                            number = 6,
                            xFraction = 0.69f,
                            yFraction = 0.78f,
                            name = "Seno maxilar izquierdo",
                            hounsfieldRange = "-950 a -1000 UH",
                            description = "Gran cavidad aérea neumática bilateral por debajo de las órbitas.",
                            teachingPearl = "El corte coronal es el estándar de oro para estudiar el complejo osteomeatal en sinusitis.",
                            pinColorHex = 0xFFF43F5E
                        ),
                        AnatomicalPin(
                            id = "cc_7",
                            number = 7,
                            xFraction = 0.50f,
                            yFraction = 0.79f,
                            name = "Tabique nasal y cornetes",
                            hounsfieldRange = "+200 a +600 UH (óseo)",
                            description = "Septo central óseo-cartilaginoso flanqueado por cornetes inferiores y medios.",
                            teachingPearl = "Evaluar desviaciones septales y permeabilidad de meatos hacia la faringe.",
                            pinColorHex = 0xFF22D3EE
                        )
                    )
                ),
                CtPlane.SAGITAL to CtSlice(
                    id = "craneo_sagittal",
                    plane = CtPlane.SAGITAL,
                    drawableResId = R.drawable.img_ct_brain_sagittal_1797525707621,
                    sliceLevelLabel = "Reconstrucción sagital estrictamente medial (cráneo y columna cervical)",
                    recommendedWindow = WindowPreset.CEREBRO,
                    pins = listOf(
                        AnatomicalPin(
                            id = "cs_1",
                            number = 1,
                            xFraction = 0.47f,
                            yFraction = 0.29f,
                            name = "Cuerpo calloso",
                            hounsfieldRange = "+25 a +32 UH",
                            description = "Comisura interhemisférica de sustancia blanca en forma de arco (rodilla, cuerpo y esplenio).",
                            teachingPearl = "Sirve de techo al ventrículo lateral y referencia clave de línea media en sagital.",
                            pinColorHex = 0xFF22D3EE
                        ),
                        AnatomicalPin(
                            id = "cs_2",
                            number = 2,
                            xFraction = 0.56f,
                            yFraction = 0.48f,
                            name = "Protuberancia (Puente)",
                            hounsfieldRange = "+30 a +36 UH",
                            description = "Prominencia anterior del tronco encefálico separada del clivus por la cisterna prepontina.",
                            teachingPearl = "La obliteración de las cisternas basales alrededor del puente alerta sobre hipertensión endocraneana.",
                            pinColorHex = 0xFFF59E0B
                        ),
                        AnatomicalPin(
                            id = "cs_3",
                            number = 3,
                            xFraction = 0.68f,
                            yFraction = 0.50f,
                            name = "Cerebelo (Vermis)",
                            hounsfieldRange = "+32 a +38 UH",
                            description = "Estructura de fosa posterior con folias características detrás del cuarto ventrículo.",
                            teachingPearl = "Verificá siempre la posición de las amígdalas cerebelosas respecto al foramen magno.",
                            pinColorHex = 0xFF10B981
                        ),
                        AnatomicalPin(
                            id = "cs_4",
                            number = 4,
                            xFraction = 0.41f,
                            yFraction = 0.43f,
                            name = "Seno esfenoidal",
                            hounsfieldRange = "-980 UH",
                            description = "Aire hipodenso anterior al clivus e inferior a la hipófisis.",
                            teachingPearl = "Vía quirúrgica transesfenoidal clásica para abordar la silla turca.",
                            pinColorHex = 0xFFA78BFA
                        ),
                        AnatomicalPin(
                            id = "cs_5",
                            number = 5,
                            xFraction = 0.36f,
                            yFraction = 0.68f,
                            name = "Paladar duro",
                            hounsfieldRange = "+700 a +1000 UH",
                            description = "Lámina ósea horizontal que separa la cavidad nasal de la cavidad oral.",
                            teachingPearl = "Referencia anatómica esencial en estudios maxilofaciales y vía aérea.",
                            pinColorHex = 0xFF38BDF8
                        ),
                        AnatomicalPin(
                            id = "cs_6",
                            number = 6,
                            xFraction = 0.51f,
                            yFraction = 0.76f,
                            name = "Cuerpos vertebrales cervicales (C2–C3)",
                            hounsfieldRange = "+400 a +900 UH",
                            description = "Alineación sagital de la columna cervical superior y apófisis odontoides.",
                            teachingPearl = "El sagital es el plano insustituible para verificar alineación vertebral y canal raquídeo en trauma.",
                            pinColorHex = 0xFFF43F5E
                        )
                    )
                )
            )
        ),
        CtRegionStudy(
            id = "torax",
            title = "Tórax y Mediastino",
            subtitle = "TC contrastada · Grandes vasos, vía aérea y parénquima",
            badge = "TÓRAX",
            clinicalContext = "Análisis sistemático mediastínico y pulmonar para identificar bifurcación de la arteria pulmonar, aorta, carina y cúpulas diafragmáticas.",
            slices = mapOf(
                CtPlane.AXIAL to CtSlice(
                    id = "torax_axial",
                    plane = CtPlane.AXIAL,
                    drawableResId = R.drawable.img_ct_thorax_axial_1797525706202,
                    sliceLevelLabel = "Corte axial a nivel del tronco pulmonar y bifurcación carinal",
                    recommendedWindow = WindowPreset.MEDIASTINO,
                    pins = listOf(
                        AnatomicalPin(
                            id = "ta_1",
                            number = 1,
                            xFraction = 0.50f,
                            yFraction = 0.16f,
                            name = "Esternón",
                            hounsfieldRange = "+500 a +1000 UH",
                            description = "Hueso plano anterior del tórax con cortical hiperdensa y médula esponjosa.",
                            teachingPearl = "Límite anterior del mediastino; recordar las líneas de unión pleural retroesternales.",
                            pinColorHex = 0xFF22D3EE
                        ),
                        AnatomicalPin(
                            id = "ta_2",
                            number = 2,
                            xFraction = 0.49f,
                            yFraction = 0.30f,
                            name = "Aorta ascendente",
                            hounsfieldRange = "+180 a +320 UH (c/c)",
                            description = "Vaso arterial circular intensamente realzado en el mediastino medio.",
                            teachingPearl = "Su diámetro normal en adultos debe ser menor a 40 mm y siempre mayor que la aorta descendente.",
                            pinColorHex = 0xFFF43F5E
                        ),
                        AnatomicalPin(
                            id = "ta_3",
                            number = 3,
                            xFraction = 0.57f,
                            yFraction = 0.31f,
                            name = "Tronco de la arteria pulmonar",
                            hounsfieldRange = "+180 a +300 UH (c/c)",
                            description = "Gran tronco vascular en 'Y' bifurcándose hacia los hilios derecho e izquierdo.",
                            teachingPearl = "Si su diámetro supera al de la aorta ascendente, sospechá hipertensión pulmonar. Sitio clave para buscar TEP.",
                            pinColorHex = 0xFFF59E0B
                        ),
                        AnatomicalPin(
                            id = "ta_4",
                            number = 4,
                            xFraction = 0.42f,
                            yFraction = 0.36f,
                            name = "Vena cava superior (VCS)",
                            hounsfieldRange = "+220 a +450 UH (c/c)",
                            description = "Estructura venosa muy densa (por llegada de contraste) a la derecha de la aorta ascendente.",
                            teachingPearl = "No confundir el artefacto de flujo o contraste concentrado en VCS con patología.",
                            pinColorHex = 0xFF38BDF8
                        ),
                        AnatomicalPin(
                            id = "ta_5",
                            number = 5,
                            xFraction = 0.55f,
                            yFraction = 0.54f,
                            name = "Aorta torácica descendente",
                            hounsfieldRange = "+180 a +300 UH (c/c)",
                            description = "Vaso arterial circular adosado al margen anterolateral izquierdo del cuerpo vertebral.",
                            teachingPearl = "Referencia anatómica clave para buscar disecciones aórticas o hematomas intramurales.",
                            pinColorHex = 0xFF10B981
                        ),
                        AnatomicalPin(
                            id = "ta_6",
                            number = 6,
                            xFraction = 0.43f,
                            yFraction = 0.49f,
                            name = "Bronquio principal derecho",
                            hounsfieldRange = "-950 a -1000 UH",
                            description = "Luz aérea hipodensa inmediatamente posterior a la arteria pulmonar derecha.",
                            teachingPearl = "El derecho es más corto, ancho y vertical que el izquierdo (mayor riesgo de cuerpos extraños).",
                            pinColorHex = 0xFFA78BFA
                        ),
                        AnatomicalPin(
                            id = "ta_7",
                            number = 7,
                            xFraction = 0.26f,
                            yFraction = 0.48f,
                            name = "Parénquima pulmonar derecho",
                            hounsfieldRange = "-700 a -850 UH",
                            description = "Tejido pulmonar aireado atravesado por ramificaciones vasculares finas.",
                            teachingPearl = "Cambiá a 'Ventana Pulmón' arriba para ver en detalle la trama intersticial, cisuras y bronquiolos.",
                            pinColorHex = 0xFF22D3EE
                        ),
                        AnatomicalPin(
                            id = "ta_8",
                            number = 8,
                            xFraction = 0.50f,
                            yFraction = 0.66f,
                            name = "Cuerpo vertebral torácico",
                            hounsfieldRange = "+400 a +950 UH",
                            description = "Vértebra dorsal que delimita el mediastino posterior y aloja el canal medular.",
                            teachingPearl = "La comparación de atenuación trabecular ayuda a detectar lesiones líticas o blásticas.",
                            pinColorHex = 0xFFF59E0B
                        )
                    )
                ),
                CtPlane.CORONAL to CtSlice(
                    id = "torax_coronal",
                    plane = CtPlane.CORONAL,
                    drawableResId = R.drawable.img_ct_thorax_coronal_1797525723341,
                    sliceLevelLabel = "Reconstrucción coronal panorámica de vía aérea y mediastino",
                    recommendedWindow = WindowPreset.PULMON,
                    pins = listOf(
                        AnatomicalPin(
                            id = "tc_1",
                            number = 1,
                            xFraction = 0.50f,
                            yFraction = 0.27f,
                            name = "Tráquea y Carina",
                            hounsfieldRange = "-980 UH",
                            description = "Columna aérea vertical central que se divide en ambos bronquios fuente a nivel T4–T5.",
                            teachingPearl = "Un ángulo carinal mayor a 90° sugiere adenopatías subcarinales o agrandamiento auricular izquierdo.",
                            pinColorHex = 0xFF22D3EE
                        ),
                        AnatomicalPin(
                            id = "tc_2",
                            number = 2,
                            xFraction = 0.56f,
                            yFraction = 0.27f,
                            name = "Botón aórtico (Cayado)",
                            hounsfieldRange = "+200 a +300 UH (c/c)",
                            description = "Curvatura superior de la aorta torácica apoyada sobre el lado izquierdo de la tráquea.",
                            teachingPearl = "Entre el botón aórtico y la arteria pulmonar izquierda se ubica la ventana aortopulmonar.",
                            pinColorHex = 0xFFF43F5E
                        ),
                        AnatomicalPin(
                            id = "tc_3",
                            number = 3,
                            xFraction = 0.54f,
                            yFraction = 0.58f,
                            name = "Silueta cardíaca",
                            hounsfieldRange = "+40 a +250 UH (c/c)",
                            description = "Cavidades cardíacas con contraste intracavitario ocupando el mediastino inferior.",
                            teachingPearl = "La vista coronal permite apreciar el eje cardíaco y la relación con ambos diafragmas.",
                            pinColorHex = 0xFFF59E0B
                        ),
                        AnatomicalPin(
                            id = "tc_4",
                            number = 4,
                            xFraction = 0.29f,
                            yFraction = 0.44f,
                            name = "Campo pulmonar derecho",
                            hounsfieldRange = "-750 UH",
                            description = "Parénquima aireado con distribución ápico-basal de vasos pulmonares.",
                            teachingPearl = "Ideal para comparar volumen pulmonar bilateral y localizar lesiones lobares.",
                            pinColorHex = 0xFF10B981
                        ),
                        AnatomicalPin(
                            id = "tc_5",
                            number = 5,
                            xFraction = 0.62f,
                            yFraction = 0.44f,
                            name = "Hilio pulmonar izquierdo",
                            hounsfieldRange = "+180 a +260 UH",
                            description = "Pedículo broncovascular entrando al pulmón izquierdo (más alto que el derecho).",
                            teachingPearl = "Regla clásica: el hilio izquierdo es más alto que el derecho en el 97% de las personas.",
                            pinColorHex = 0xFF38BDF8
                        ),
                        AnatomicalPin(
                            id = "tc_6",
                            number = 6,
                            xFraction = 0.30f,
                            yFraction = 0.72f,
                            name = "Hemidiafragma derecho e hígado",
                            hounsfieldRange = "+45 a +65 UH (hígado)",
                            description = "Cúpula muscular que separa el pulmón derecho del lóbulo hepático derecho.",
                            teachingPearl = "El hemidiafragma derecho suele estar 1–2 cm más elevado por la presencia del hígado.",
                            pinColorHex = 0xFFA78BFA
                        )
                    )
                ),
                CtPlane.SAGITAL to CtSlice(
                    id = "torax_sagittal",
                    plane = CtPlane.SAGITAL,
                    drawableResId = R.drawable.img_ct_thorax_sagittal_1797525724530,
                    sliceLevelLabel = "Reconstrucción sagital mediastínica y de columna dorsal",
                    recommendedWindow = WindowPreset.MEDIASTINO,
                    pins = listOf(
                        AnatomicalPin(
                            id = "ts_1",
                            number = 1,
                            xFraction = 0.29f,
                            yFraction = 0.35f,
                            name = "Esternón (Manubrio y cuerpo)",
                            hounsfieldRange = "+500 a +1000 UH",
                            description = "Pared ósea anterior del tórax vista de perfil, mostrando el ángulo de Louis.",
                            teachingPearl = "El plano a nivel del ángulo esternal (T4–T5) divide el mediastino superior del inferior.",
                            pinColorHex = 0xFF22D3EE
                        ),
                        AnatomicalPin(
                            id = "ts_2",
                            number = 2,
                            xFraction = 0.46f,
                            yFraction = 0.33f,
                            name = "Arco (Cayado) de la aorta",
                            hounsfieldRange = "+200 a +300 UH (c/c)",
                            description = "Curva vascular completa dando origen a los troncos supraaórticos.",
                            teachingPearl = "El sagital oblicuo ('vista en bastón de caramelo') es el plano favorito para ver la aorta completa.",
                            pinColorHex = 0xFFF43F5E
                        ),
                        AnatomicalPin(
                            id = "ts_3",
                            number = 3,
                            xFraction = 0.42f,
                            yFraction = 0.57f,
                            name = "Corazón (Ventrículo y aurícula)",
                            hounsfieldRange = "+45 a +250 UH",
                            description = "Cámara cardíaca anterior (VD) adosada detrás del esternón.",
                            teachingPearl = "El ventrículo derecho es la cavidad más anterior del corazón; clave en trauma torácico.",
                            pinColorHex = 0xFFF59E0B
                        ),
                        AnatomicalPin(
                            id = "ts_4",
                            number = 4,
                            xFraction = 0.71f,
                            yFraction = 0.46f,
                            name = "Columna torácica",
                            hounsfieldRange = "+400 a +900 UH",
                            description = "Cuerpos vertebrales dorsales y canal medular alineados posteriormente.",
                            teachingPearl = "Siempre chequeá la altura de los cuerpos vertebrales en sagital para no pasar por alto aplastamientos osteoporóticos.",
                            pinColorHex = 0xFF10B981
                        ),
                        AnatomicalPin(
                            id = "ts_5",
                            number = 5,
                            xFraction = 0.41f,
                            yFraction = 0.73f,
                            name = "Cúpula diafragmática e hígado",
                            hounsfieldRange = "+50 a +70 UH",
                            description = "Interfase convexa entre el aire basal pulmonar y el parénquima hepático.",
                            teachingPearl = "El receso costofrénico posterior desciende mucho más abajo que el anterior.",
                            pinColorHex = 0xFF38BDF8
                        ),
                        AnatomicalPin(
                            id = "ts_6",
                            number = 6,
                            xFraction = 0.61f,
                            yFraction = 0.62f,
                            name = "Lóbulo inferior pulmonar",
                            hounsfieldRange = "-750 UH",
                            description = "Segmentos basales posteriores aireados por delante de la columna dorsal.",
                            teachingPearl = "Los derrames pleurales y consolidaciones por decúbito se acumulan primero en esta zona declive.",
                            pinColorHex = 0xFFA78BFA
                        )
                    )
                )
            )
        ),
        CtRegionStudy(
            id = "abdomen",
            title = "Abdomen y Pelvis",
            subtitle = "Fase venosa portal · Vísceras macizas, retroperitoneo y vasos",
            badge = "ABDOMEN",
            clinicalContext = "Estudio abdominopélvico en fase portal (~70 seg post-contraste) para identificar hígado, sistema porta, bazo, páncreas, riñones y ejes arteriales.",
            slices = mapOf(
                CtPlane.AXIAL to CtSlice(
                    id = "abdomen_axial",
                    plane = CtPlane.AXIAL,
                    drawableResId = R.drawable.img_ct_abdomen_axial_1797525726201,
                    sliceLevelLabel = "Corte axial en abdomen superior (hilio hepático y riñones)",
                    recommendedWindow = WindowPreset.STANDARD,
                    pins = listOf(
                        AnatomicalPin(
                            id = "aa_1",
                            number = 1,
                            xFraction = 0.28f,
                            yFraction = 0.35f,
                            name = "Hígado (Lóbulo derecho)",
                            hounsfieldRange = "+55 a +75 UH",
                            description = "Parénquima homogéneo de mayor volumen en hipocondrio derecho.",
                            teachingPearl = "El hígado normal siempre debe ser igual o más denso que el bazo; si está más oscuro, sospechá esteatosis.",
                            pinColorHex = 0xFF22D3EE
                        ),
                        AnatomicalPin(
                            id = "aa_2",
                            number = 2,
                            xFraction = 0.45f,
                            yFraction = 0.42f,
                            name = "Vena porta",
                            hounsfieldRange = "+130 a +190 UH (portal)",
                            description = "Tronco venoso principal ingresando por el hilio hepático y ramificándose.",
                            teachingPearl = "Aporta el 75% del flujo sanguíneo hepático y se realza al máximo en la fase venosa portal.",
                            pinColorHex = 0xFF38BDF8
                        ),
                        AnatomicalPin(
                            id = "aa_3",
                            number = 3,
                            xFraction = 0.84f,
                            yFraction = 0.56f,
                            name = "Bazo",
                            hounsfieldRange = "+50 a +65 UH (portal)",
                            description = "Órgano semilunar en hipocondrio izquierdo de atenuación homogénea en fase portal.",
                            teachingPearl = "En fase arterial puede verse heterogéneo ('patrón atigrado'); en fase portal se vuelve uniforme.",
                            pinColorHex = 0xFFF59E0B
                        ),
                        AnatomicalPin(
                            id = "aa_4",
                            number = 4,
                            xFraction = 0.69f,
                            yFraction = 0.32f,
                            name = "Estómago (Cámara gástrica)",
                            hounsfieldRange = "-900 a +20 UH",
                            description = "Víscera hueca anterior con contenido aéreo-líquido y pared realzada.",
                            teachingPearl = "Su pared distendida no debe superar los 5 mm de espesor.",
                            pinColorHex = 0xFF10B981
                        ),
                        AnatomicalPin(
                            id = "aa_5",
                            number = 5,
                            xFraction = 0.59f,
                            yFraction = 0.52f,
                            name = "Páncreas (Cuerpo y cola)",
                            hounsfieldRange = "+45 a +70 UH",
                            description = "Órgano retroperitoneal de aspecto lobulado por delante de los vasos esplénicos.",
                            teachingPearl = "Ubicado por delante de la vena esplénica y detrás del estómago (transcavidad de los epiplones).",
                            pinColorHex = 0xFFA78BFA
                        ),
                        AnatomicalPin(
                            id = "aa_6",
                            number = 6,
                            xFraction = 0.53f,
                            yFraction = 0.52f,
                            name = "Aorta abdominal",
                            hounsfieldRange = "+160 a +250 UH (c/c)",
                            description = "Vaso arterial redondeado inmediatamente anterior e izquierdo al cuerpo vertebral.",
                            teachingPearl = "Calibre normal < 3 cm; mayor a 3 cm define aneurisma de aorta abdominal.",
                            pinColorHex = 0xFFF43F5E
                        ),
                        AnatomicalPin(
                            id = "aa_7",
                            number = 7,
                            xFraction = 0.36f,
                            yFraction = 0.64f,
                            name = "Riñón derecho",
                            hounsfieldRange = "+120 a +200 UH (corteza)",
                            description = "Órgano retroperitoneal con clara diferenciación corticomedular.",
                            teachingPearl = "Suele estar ligeramente más descendido que el izquierdo debido al volumen hepático.",
                            pinColorHex = 0xFF22D3EE
                        ),
                        AnatomicalPin(
                            id = "aa_8",
                            number = 8,
                            xFraction = 0.66f,
                            yFraction = 0.63f,
                            name = "Riñón izquierdo",
                            hounsfieldRange = "+120 a +200 UH (corteza)",
                            description = "Parénquima renal izquierdo con seno renal graso central hipodenso.",
                            teachingPearl = "Para buscar litiasis urinaria, revisá primero un corte sin contraste para no enmascarar cálculos.",
                            pinColorHex = 0xFF10B981
                        ),
                        AnatomicalPin(
                            id = "aa_9",
                            number = 9,
                            xFraction = 0.50f,
                            yFraction = 0.67f,
                            name = "Cuerpo vertebral lumbar",
                            hounsfieldRange = "+350 a +850 UH",
                            description = "Vértebra lumbar posterior rodeada por músculos psoas y espinales.",
                            teachingPearl = "Excelente referencia espacial para delimitar el espacio retroperitoneal.",
                            pinColorHex = 0xFFF59E0B
                        )
                    )
                ),
                CtPlane.CORONAL to CtSlice(
                    id = "abdomen_coronal",
                    plane = CtPlane.CORONAL,
                    drawableResId = R.drawable.img_ct_abdomen_coronal_1797525740013,
                    sliceLevelLabel = "Reconstrucción coronal abdominopélvica completa",
                    recommendedWindow = WindowPreset.STANDARD,
                    pins = listOf(
                        AnatomicalPin(
                            id = "ac_1",
                            number = 1,
                            xFraction = 0.33f,
                            yFraction = 0.25f,
                            name = "Hígado",
                            hounsfieldRange = "+60 UH",
                            description = "Lóbulo hepático derecho moldeado bajo la cúpula diafragmática.",
                            teachingPearl = "El plano coronal ofrece una vista anatómica intuitiva similar a la disección quirúrgica.",
                            pinColorHex = 0xFF22D3EE
                        ),
                        AnatomicalPin(
                            id = "ac_2",
                            number = 2,
                            xFraction = 0.46f,
                            yFraction = 0.30f,
                            name = "Confluencia portal intrahepática",
                            hounsfieldRange = "+150 UH",
                            description = "Ramas portales derechas e izquierdas distribuyéndose por los segmentos hepáticos.",
                            teachingPearl = "Las venas portales dividen el hígado en segmentos superiores e inferiores según Couinaud.",
                            pinColorHex = 0xFF38BDF8
                        ),
                        AnatomicalPin(
                            id = "ac_3",
                            number = 3,
                            xFraction = 0.74f,
                            yFraction = 0.30f,
                            name = "Bazo",
                            hounsfieldRange = "+58 UH",
                            description = "Víscera maciza en el cuadrante superior izquierdo por encima del riñón.",
                            teachingPearl = "Valorá su diámetro longitudinal (< 12–13 cm) en coronal para diagnosticar esplenomegalia.",
                            pinColorHex = 0xFFF59E0B
                        ),
                        AnatomicalPin(
                            id = "ac_4",
                            number = 4,
                            xFraction = 0.37f,
                            yFraction = 0.43f,
                            name = "Riñón derecho",
                            hounsfieldRange = "+150 UH",
                            description = "Eje longitudinal renal derecho y pedículo vascular.",
                            teachingPearl = "La vista coronal permite seguir uréteres y detectar hidronefrosis en toda su extensión.",
                            pinColorHex = 0xFF10B981
                        ),
                        AnatomicalPin(
                            id = "ac_5",
                            number = 5,
                            xFraction = 0.63f,
                            yFraction = 0.38f,
                            name = "Riñón izquierdo",
                            hounsfieldRange = "+150 UH",
                            description = "Eje renal izquierdo claramente más alto que el contralateral.",
                            teachingPearl = "Su vena renal cruza por delante de la aorta ('pinza aortomesentérica').",
                            pinColorHex = 0xFFA78BFA
                        ),
                        AnatomicalPin(
                            id = "ac_6",
                            number = 6,
                            xFraction = 0.51f,
                            yFraction = 0.27f,
                            name = "Aorta abdominal",
                            hounsfieldRange = "+180 UH",
                            description = "Eje arterial vertical central descendiendo hacia la bifurcación ilíaca.",
                            teachingPearl = "Seguí su calibre en todo su trayecto desde el hiato diafragmático hasta L4.",
                            pinColorHex = 0xFFF43F5E
                        ),
                        AnatomicalPin(
                            id = "ac_7",
                            number = 7,
                            xFraction = 0.43f,
                            yFraction = 0.57f,
                            name = "Músculo psoas mayor",
                            hounsfieldRange = "+40 a +55 UH",
                            description = "Músculo triangular simétrico flanqueando la columna lumbar.",
                            teachingPearl = "La asimetría o colección en el psoas sugiere absceso o hematoma retroperitoneal.",
                            pinColorHex = 0xFF22D3EE
                        ),
                        AnatomicalPin(
                            id = "ac_8",
                            number = 8,
                            xFraction = 0.50f,
                            yFraction = 0.85f,
                            name = "Vejiga urinaria",
                            hounsfieldRange = "0 a +15 UH",
                            description = "Reservorio pélvico ovalado hipodenso lleno de orina entre ambas palas ilíacas.",
                            teachingPearl = "De gran utilidad para evaluar grosor parietal, litiasis vesical o líquido libre en fondo de saco.",
                            pinColorHex = 0xFF38BDF8
                        )
                    )
                ),
                CtPlane.SAGITAL to CtSlice(
                    id = "abdomen_sagittal",
                    plane = CtPlane.SAGITAL,
                    drawableResId = R.drawable.img_ct_abdomen_sagittal_1797525740110,
                    sliceLevelLabel = "Reconstrucción sagital medial (aorta, ramas viscerales y columna lumbar)",
                    recommendedWindow = WindowPreset.STANDARD,
                    pins = listOf(
                        AnatomicalPin(
                            id = "as_1",
                            number = 1,
                            xFraction = 0.41f,
                            yFraction = 0.24f,
                            name = "Hígado (Lóbulo izquierdo)",
                            hounsfieldRange = "+60 UH",
                            description = "Porción anterior y superior debajo de la parrilla costal y diafragma.",
                            teachingPearl = "En sagital medial se observa su borde anterior agudo y su relación con el estómago.",
                            pinColorHex = 0xFF22D3EE
                        ),
                        AnatomicalPin(
                            id = "as_2",
                            number = 2,
                            xFraction = 0.55f,
                            yFraction = 0.38f,
                            name = "Aorta abdominal",
                            hounsfieldRange = "+200 UH (c/c)",
                            description = "Gran tronco arterial longitudinal por delante de los cuerpos vertebrales.",
                            teachingPearl = "El corte sagital muestra de perfil la emergencia de todas las arterias viscerales impares.",
                            pinColorHex = 0xFFF43F5E
                        ),
                        AnatomicalPin(
                            id = "as_3",
                            number = 3,
                            xFraction = 0.48f,
                            yFraction = 0.35f,
                            name = "Tronco celíaco",
                            hounsfieldRange = "+190 UH",
                            description = "Primera gran rama anterior de la aorta abdominal a nivel de T12–L1.",
                            teachingPearl = "Da origen a la arteria hepática común, esplénica y gástrica izquierda.",
                            pinColorHex = 0xFFF59E0B
                        ),
                        AnatomicalPin(
                            id = "as_4",
                            number = 4,
                            xFraction = 0.46f,
                            yFraction = 0.45f,
                            name = "Arteria mesentérica superior (AMS)",
                            hounsfieldRange = "+190 UH",
                            description = "Segunda rama anterior naciendo a nivel de L1 en ángulo agudo descendente.",
                            teachingPearl = "Un ángulo aortomesentérico menor a 22° puede comprimir el duodeno o la vena renal izquierda (síndrome del cascanueces).",
                            pinColorHex = 0xFF10B981
                        ),
                        AnatomicalPin(
                            id = "as_5",
                            number = 5,
                            xFraction = 0.60f,
                            yFraction = 0.44f,
                            name = "Columna lumbar (L1–L5)",
                            hounsfieldRange = "+400 a +900 UH",
                            description = "Cuerpos vertebrales, discos intervertebrales y lordosis fisiológica.",
                            teachingPearl = "La vista sagital permite identificar de inmediato espondilolistesis o fracturas vertebrales.",
                            pinColorHex = 0xFFA78BFA
                        ),
                        AnatomicalPin(
                            id = "as_6",
                            number = 6,
                            xFraction = 0.68f,
                            yFraction = 0.72f,
                            name = "Sacro",
                            hounsfieldRange = "+400 a +850 UH",
                            description = "Hueso fusionado triangular posterior cerrando el anillo pélvico.",
                            teachingPearl = "Formando el promontorio sacro junto con L5.",
                            pinColorHex = 0xFF38BDF8
                        ),
                        AnatomicalPin(
                            id = "as_7",
                            number = 7,
                            xFraction = 0.51f,
                            yFraction = 0.81f,
                            name = "Vejiga urinaria",
                            hounsfieldRange = "0 a +15 UH",
                            description = "Estructura pélvica anterior llena de líquido por detrás del pubis.",
                            teachingPearl = "Separada del sacro por el recto; referencia fundamental en ginecología y urología.",
                            pinColorHex = 0xFF22D3EE
                        )
                    )
                )
            )
        )
    )

    val hounsfieldScale: List<HounsfieldEntry> = listOf(
        HounsfieldEntry(
            tissue = "Aire",
            rangeLabel = "-1000 UH",
            representativeUh = -1000,
            appearance = "Negro absoluto (muy hipodenso)",
            clinicalExample = "Tráquea, senos paranasales, neumotórax, neumoperitoneo",
            swatchColorHex = 0xFF05080E
        ),
        HounsfieldEntry(
            tissue = "Parénquima pulmonar",
            rangeLabel = "-850 a -500 UH",
            representativeUh = -700,
            appearance = "Muy oscuro con trama vascular fina",
            clinicalExample = "Pulmón aireado normal; el enfisema baja aún más (-950 UH)",
            swatchColorHex = 0xFF1E293B
        ),
        HounsfieldEntry(
            tissue = "Tejido adiposo (Grasa)",
            rangeLabel = "-120 a -50 UH",
            representativeUh = -80,
            appearance = "Gris oscuro (hipodenso)",
            clinicalExample = "Tejido celular subcutáneo, grasa retroperitoneal, mesenterio",
            swatchColorHex = 0xFF334155
        ),
        HounsfieldEntry(
            tissue = "Agua / LCR / Orina",
            rangeLabel = "0 a +15 UH",
            representativeUh = 0,
            appearance = "Gris neutro oscuro (hipodenso)",
            clinicalExample = "Ventrículos cerebrales, vesícula biliar, vejiga, quistes simples",
            swatchColorHex = 0xFF475569
        ),
        HounsfieldEntry(
            tissue = "Sustancia blanca y gris",
            rangeLabel = "+25 a +42 UH",
            representativeUh = 35,
            appearance = "Gris intermedio (isodenso)",
            clinicalExample = "Corteza cerebral (+38 UH) levemente más brillante que sustancia blanca (+28 UH)",
            swatchColorHex = 0xFF64748B
        ),
        HounsfieldEntry(
            tissue = "Vísceras macizas y músculo",
            rangeLabel = "+40 a +70 UH",
            representativeUh = 55,
            appearance = "Gris claro homogéneo",
            clinicalExample = "Hígado (+60 UH), bazo (+50 UH), músculo psoas (+45 UH)",
            swatchColorHex = 0xFF94A3B8
        ),
        HounsfieldEntry(
            tissue = "Sangre aguda / Coágulo",
            rangeLabel = "+55 a +85 UH",
            representativeUh = 70,
            appearance = "Blanco suave (hiperdenso sin contraste)",
            clinicalExample = "Hematoma agudo intracraneal, hemorragia subaracnoidea",
            swatchColorHex = 0xFFF43F5E
        ),
        HounsfieldEntry(
            tissue = "Contraste yodado intravascular",
            rangeLabel = "+130 a +350 UH",
            representativeUh = 220,
            appearance = "Muy brillante (hiperdenso)",
            clinicalExample = "Aorta, arteria pulmonar, vena porta y corteza renal en fase arterial/portal",
            swatchColorHex = 0xFF22D3EE
        ),
        HounsfieldEntry(
            tissue = "Hueso cortical y calcificaciones",
            rangeLabel = "+400 a +1200 UH",
            representativeUh = 1000,
            appearance = "Blanco intenso",
            clinicalExample = "Calota craneana, vértebras, esternón, litiasis cálcicas",
            swatchColorHex = 0xFFE2E8F0
        ),
        HounsfieldEntry(
            tissue = "Metal / Prótesis",
            rangeLabel = "+2000 a +3000+ UH",
            representativeUh = 3000,
            appearance = "Blanco saturado con artefacto en estrella",
            clinicalExample = "Prótesis articulares, amalgamas dentales, clips quirúrgicos",
            swatchColorHex = 0xFFF59E0B
        )
    )

    fun generateQuizQuestions(regionFilterId: String? = null, count: Int = 10): List<QuizQuestion> {
        val targetStudies = if (regionFilterId == null) {
            studies
        } else {
            studies.filter { it.id == regionFilterId }
        }
        val allPinNames = studies.flatMap { study ->
            study.slices.values.flatMap { slice -> slice.pins.map { it.name } }
        }.distinct()

        val candidates = targetStudies.flatMap { study ->
            study.slices.values.flatMap { slice ->
                slice.pins.map { pin ->
                    val distractors = allPinNames
                        .filter { it != pin.name }
                        .shuffled()
                        .take(3)
                    val options = (distractors + pin.name).shuffled()
                    QuizQuestion(
                        id = "${slice.id}_${pin.id}",
                        regionTitle = study.title,
                        slice = slice,
                        targetPin = pin,
                        options = options,
                        correctOption = pin.name
                    )
                }
            }
        }
        return candidates.shuffled().take(count)
    }
}
