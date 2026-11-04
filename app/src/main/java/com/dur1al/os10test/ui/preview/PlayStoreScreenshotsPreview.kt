package com.dur1al.os10test.ui.preview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dur1al.os10test.ui.theme.*

@Composable
fun ScreenshotContainer(
    headerTitle: String,
    headerSubtitle: String,
    badgeText: String = "100% GRATIS",
    content: @Composable () -> Unit
) {
    Os10testTheme {
        Surface(
            modifier = Modifier
                .width(360.dp)
                .height(720.dp),
            color = Color(0xFF0A0910)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Banner
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF1E1B2A),
                    border = BorderStroke(1.dp, SoftPurplePrimary.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SoftPurplePrimary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = headerTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            fontSize = 17.sp,
                            lineHeight = 22.sp
                        )

                        Text(
                            text = headerSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftPurpleTertiary,
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Phone Frame Body
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .border(2.dp, SoftPurplePrimary.copy(alpha = 0.4f), RoundedCornerShape(24.dp)),
                    color = DarkPurpleBackground
                ) {
                    Box(modifier = Modifier.padding(14.dp)) {
                        content()
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
fun PlayStoreScreenshot1_Home() {
    ScreenshotContainer(
        headerTitle = "TEST GUARDIA OS-10\nLEY 21.659 DE SEGURIDAD PRIVADA",
        headerSubtitle = "Sin registros ni cobros. Prepara tu examen gratis.",
        badgeText = "100% GRATIS Y LIBRE"
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hero Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkPurpleSurface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = SoftPurplePrimary,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "OS-10 SEGURIDAD",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                    Text(
                        text = "Manual de Preparación de Examen",
                        fontSize = 12.sp,
                        color = LightText
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("100%", fontWeight = FontWeight.Bold, color = SoftPurplePrimary, fontSize = 16.sp)
                            Text("Gratuito", fontSize = 11.sp, color = LightText)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Ley 21.659", fontWeight = FontWeight.Bold, color = WarningYellow, fontSize = 16.sp)
                            Text("Actualizada", fontSize = 11.sp, color = LightText)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Official Exam Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SoftPurpleSecondary.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Assignment,
                        contentDescription = null,
                        tint = SoftPurplePrimary,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Simulacro de examen OS-10",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                        Text(
                            text = "60 preguntas V/F • 60 min",
                            fontSize = 12.sp,
                            color = LightText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Repaso Rapido Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkPurpleSurfaceVariant)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = WarningYellow,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Cuestionario Exprés",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                        Text(
                            text = "15 preguntas rápidas para repasar",
                            fontSize = 11.sp,
                            color = LightText
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
fun PlayStoreScreenshot2_Quiz() {
    ScreenshotContainer(
        headerTitle = "SIMULACRO Y EVALUACIÓN\nRESPUESTAS CON EXPLICACIÓN",
        headerSubtitle = "Evaluación instantánea sin límite de intentos.",
        badgeText = "CORRECCIÓN INSTANTÁNEA"
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Pregunta 12 de 60", fontWeight = FontWeight.Bold, color = LightText, fontSize = 12.sp)
                Text("Nota: 6.8", fontWeight = FontWeight.Black, color = SuccessGreen, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { 0.24f },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = SoftPurplePrimary,
                trackColor = DarkPurpleSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Question Box
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = DarkPurpleSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "¿La Ley 21.659 exige que los guardias de seguridad cuenten con curso de formación vigente certificado?",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Option TRUE (Correct Selected)
            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("VERDADERO", fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Option FALSE
            OutlinedButton(
                onClick = {},
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = LightText)
            ) {
                Text("FALSO", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Explanation Box
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.15f)),
                border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "¡CORRECTO!",
                        fontWeight = FontWeight.Black,
                        color = SuccessGreen,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "La Ley 21.659 y la normativa OS-10 establecen la capacitación obligatoria y acreditación para el personal de seguridad privada.",
                        fontSize = 11.sp,
                        color = LightText,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
fun PlayStoreScreenshot3_Survival() {
    ScreenshotContainer(
        headerTitle = "MODO SUPERVIVENCIA\nPON A PRUEBA TUS CONOCIMIENTOS",
        headerSubtitle = "Desafía tus límites con rachas continuas de preguntas.",
        badgeText = "DESAFÍO Y RACHAS"
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkPurpleSurface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = WarningYellow,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "RACHA ACTUAL: 18",
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Mejor Racha Histórica: 24 aciertos seguidos",
                        fontSize = 11.sp,
                        color = LightText
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkPurpleSurfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "¿Las empresas de seguridad privada deben contar con autorización previa de la autoridad fiscalizadora?",
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SoftPurplePrimary),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("VERDADERO", fontWeight = FontWeight.ExtraBold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = {},
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("FALSO", fontWeight = FontWeight.Bold, color = LightText)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
fun PlayStoreScreenshot4_Study() {
    ScreenshotContainer(
        headerTitle = "GLOSARIO Y MATERIAL LEY 21.659\nTODO LO QUE NECESITAS SABER",
        headerSubtitle = "Glosario técnico, tarjetas de estudio y portal digital.",
        badgeText = "ESTUDIO COMPLETO"
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = "Directiva de Funcionamiento",
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SoftPurplePrimary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SoftPurplePrimary,
                    unfocusedBorderColor = SoftPurplePrimary.copy(alpha = 0.5f),
                    focusedContainerColor = DarkPurpleSurface,
                    unfocusedContainerColor = DarkPurpleSurface
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkPurpleSurface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Directiva de Funcionamiento",
                        fontWeight = FontWeight.Bold,
                        color = SoftPurplePrimary,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Documento legal donde se detallan las medidas de seguridad, personal, horarios y elementos de protección que implementa una entidad obligada o empresa de seguridad.",
                        fontSize = 12.sp,
                        color = LightText,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkPurpleSurface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Prefectura OS-10",
                        fontWeight = FontWeight.Bold,
                        color = SoftPurplePrimary,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Unidad de Carabineros de Chile encargada de la fiscalización y control de la seguridad privada a nivel nacional.",
                        fontSize = 12.sp,
                        color = LightText,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}
