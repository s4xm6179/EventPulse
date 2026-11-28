package com.saksham.eventpulse.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saksham.eventpulse.core.DateUtils
import com.saksham.eventpulse.domain.model.EventCategory
import com.saksham.eventpulse.domain.model.EventStatus
import com.saksham.eventpulse.ui.theme.PrimaryViolet
import com.saksham.eventpulse.ui.theme.StatusError
import com.saksham.eventpulse.ui.theme.StatusSuccess
import com.saksham.eventpulse.ui.theme.StatusWarning

@Composable
fun EventDateBadge(
    timestamp: Long,
    modifier: Modifier = Modifier
) {
    val (day, month) = DateUtils.formatDayMonth(timestamp)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = day,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = PrimaryViolet
            )
            Text(
                text = month,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun CategoryBadge(
    category: EventCategory,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(PrimaryViolet.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = category.displayName,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = PrimaryViolet
        )
    }
}

@Composable
fun EventStatusBadge(
    status: EventStatus,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, text) = when (status) {
        EventStatus.PUBLISHED -> Triple(StatusSuccess.copy(alpha = 0.15f), StatusSuccess, "Upcoming")
        EventStatus.CANCELLED -> Triple(StatusError.copy(alpha = 0.15f), StatusError, "Cancelled")
        EventStatus.COMPLETED -> Triple(Color.Gray.copy(alpha = 0.15f), Color.Gray, "Completed")
        EventStatus.DRAFT -> Triple(StatusWarning.copy(alpha = 0.15f), StatusWarning, "Draft")
        EventStatus.PENDING_APPROVAL -> Triple(StatusWarning.copy(alpha = 0.15f), StatusWarning, "Pending")
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = textColor
        )
    }
}

@Composable
fun PriceBadge(
    price: Double,
    currency: String = "INR",
    modifier: Modifier = Modifier
) {
    val text = if (price <= 0.0) "FREE" else "₹${price.toInt()}"
    val bgColor = if (price <= 0.0) StatusSuccess else PrimaryViolet
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
    }
}
