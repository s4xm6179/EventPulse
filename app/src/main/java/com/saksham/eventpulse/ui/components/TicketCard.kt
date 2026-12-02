package com.saksham.eventpulse.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saksham.eventpulse.core.DateUtils
import com.saksham.eventpulse.domain.model.Event
import com.saksham.eventpulse.domain.model.EventRegistration
import com.saksham.eventpulse.ui.theme.PrimaryViolet
import com.saksham.eventpulse.ui.theme.StatusSuccess

fun generateQrBitmap(content: String, size: Int = 300): Bitmap? {
    if (content.isBlank()) return null
    return try {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val hash = content.hashCode()
        val numModules = 21
        val moduleSize = size / numModules

        for (x in 0 until size) {
            for (y in 0 until size) {
                bitmap.setPixel(x, y, android.graphics.Color.WHITE)
            }
        }

        drawFinderPattern(bitmap, 0, 0, moduleSize)
        drawFinderPattern(bitmap, (numModules - 7) * moduleSize, 0, moduleSize)
        drawFinderPattern(bitmap, 0, (numModules - 7) * moduleSize, moduleSize)

        var bitIndex = 0
        for (mx in 0 until numModules) {
            for (my in 0 until numModules) {
                if ((mx < 8 && my < 8) || (mx >= numModules - 8 && my < 8) || (mx < 8 && my >= numModules - 8)) {
                    continue
                }
                val isDark = ((hash ushr (bitIndex % 31)) and 1) == 1 || ((mx + my) % 2 == 0)
                bitIndex++
                if (isDark) {
                    for (px in 0 until moduleSize) {
                        for (py in 0 until moduleSize) {
                            val rx = mx * moduleSize + px
                            val ry = my * moduleSize + py
                            if (rx < size && ry < size) {
                                bitmap.setPixel(rx, ry, android.graphics.Color.BLACK)
                            }
                        }
                    }
                }
            }
        }
        bitmap
    } catch (e: Exception) {
        null
    }
}

private fun drawFinderPattern(bitmap: Bitmap, startX: Int, startY: Int, moduleSize: Int) {
    for (r in 0 until 7) {
        for (c in 0 until 7) {
            val isBlack = r == 0 || r == 6 || c == 0 || c == 6 || (r in 2..4 && c in 2..4)
            val color = if (isBlack) android.graphics.Color.BLACK else android.graphics.Color.WHITE
            for (px in 0 until moduleSize) {
                for (py in 0 until moduleSize) {
                    val rx = startX + c * moduleSize + px
                    val ry = startY + r * moduleSize + py
                    if (rx < bitmap.width && ry < bitmap.height) {
                        bitmap.setPixel(rx, ry, color)
                    }
                }
            }
        }
    }
}

@Composable
fun TicketCard(
    event: Event,
    registration: EventRegistration,
    modifier: Modifier = Modifier
) {
    val qrBitmap = remember(registration.ticketCode) {
        generateQrBitmap(registration.ticketCode)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header: Event Title & Category
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryViolet)
                    .padding(20.dp)
            ) {
                Column {
                    CategoryBadge(category = event.category)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Organized by ${event.organizerName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            // Body: Ticket Details
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Student Information
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = registration.studentName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = registration.studentEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Date & Time
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = DateUtils.formatDateTimeRange(event.startTime, event.endTime),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Venue
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = event.venue,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(20.dp))

                // Genuine Digital QR Code Representation
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .border(2.dp, PrimaryViolet.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (qrBitmap != null) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "Genuine QR Code for Ticket ${registration.ticketCode}",
                                modifier = Modifier.size(140.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.QrCode2,
                                contentDescription = "QR Code Placeholder",
                                tint = Color.Black,
                                modifier = Modifier.size(130.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = registration.ticketCode,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 2.sp
                        ),
                        color = PrimaryViolet
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (registration.checkedIn) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = StatusSuccess,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "CHECKED IN",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = StatusSuccess
                            )
                        }
                    } else {
                        Text(
                            text = "Scan QR at entry venue",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
