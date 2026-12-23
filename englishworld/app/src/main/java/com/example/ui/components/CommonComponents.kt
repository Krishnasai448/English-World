package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R

fun iconForKey(key: String): ImageVector = when (key) {
    "waving_hand" -> Icons.Rounded.WavingHand
    "wb_sunny", "sunny" -> Icons.Rounded.WbSunny
    "wb_twilight" -> Icons.Rounded.WbTwilight
    "volunteer_activism" -> Icons.Rounded.VolunteerActivism
    "favorite" -> Icons.Rounded.Favorite
    "sentiment_dissatisfied" -> Icons.Rounded.SentimentDissatisfied
    "sentiment_very_satisfied" -> Icons.Rounded.SentimentVerySatisfied
    "sentiment_neutral" -> Icons.Rounded.SentimentNeutral
    "home" -> Icons.Rounded.Home
    "directions_walk" -> Icons.Rounded.DirectionsWalk
    "record_voice_over" -> Icons.Rounded.RecordVoiceOver
    "looks_one" -> Icons.Rounded.LooksOne
    "looks_two" -> Icons.Rounded.LooksTwo
    "looks_5" -> Icons.Rounded.Looks5
    "pin" -> Icons.Rounded.Pin
    "payments" -> Icons.Rounded.Payments
    "palette" -> Icons.Rounded.Palette
    "water_drop", "local_drink" -> Icons.Rounded.WaterDrop
    "eco", "park", "grass" -> Icons.Rounded.Eco
    "light_mode" -> Icons.Rounded.LightMode
    "cloud" -> Icons.Rounded.Cloud
    "contrast" -> Icons.Rounded.Contrast
    "family_restroom" -> Icons.Rounded.FamilyRestroom
    "person" -> Icons.Rounded.Person
    "boy" -> Icons.Rounded.Boy
    "girl" -> Icons.Rounded.Girl
    "groups" -> Icons.Rounded.Groups
    "rice_bowl", "restaurant", "breakfast_dining" -> Icons.Rounded.Restaurant
    "emoji_food_beverage" -> Icons.Rounded.LocalCafe
    "bakery_dining" -> Icons.Rounded.BakeryDining
    "nutrition", "local_florist", "spa" -> Icons.Rounded.LocalFlorist
    "sell" -> Icons.Rounded.Sell
    "percent" -> Icons.Rounded.Percent
    "receipt_long" -> Icons.Rounded.ReceiptLong
    "checkroom" -> Icons.Rounded.Checkroom
    "attach_money" -> Icons.Rounded.AttachMoney
    "savings" -> Icons.Rounded.Savings
    "confirmation_number" -> Icons.Rounded.ConfirmationNumber
    "train", "directions_railway" -> Icons.Rounded.Train
    "explore" -> Icons.Rounded.Explore
    "luggage" -> Icons.Rounded.Luggage
    "badge" -> Icons.Rounded.Badge
    "flight" -> Icons.Rounded.Flight
    "bedtime" -> Icons.Rounded.Bedtime
    "psychology" -> Icons.Rounded.Psychology
    "celebration" -> Icons.Rounded.Celebration
    "chair" -> Icons.Rounded.Chair
    "table_restaurant" -> Icons.Rounded.TableRestaurant
    "smartphone" -> Icons.Rounded.Smartphone
    "menu_book", "auto_stories" -> Icons.Rounded.MenuBook
    "schedule", "today", "history" -> Icons.Rounded.Schedule
    "pets" -> Icons.Rounded.Pets
    "flutter_dash" -> Icons.Rounded.FlutterDash
    "calendar_month", "event_available" -> Icons.Rounded.CalendarMonth
    "timer" -> Icons.Rounded.Timer
    "event_busy" -> Icons.Rounded.EventBusy
    "sync" -> Icons.Rounded.Sync
    "workspace_premium" -> Icons.Rounded.WorkspacePremium
    "bolt" -> Icons.Rounded.Bolt
    "trending_up", "auto_graph" -> Icons.AutoMirrored.Rounded.TrendingUp
    "hearing" -> Icons.Rounded.Hearing
    "lightbulb" -> Icons.Rounded.Lightbulb
    "local_hospital" -> Icons.Rounded.LocalHospital
    "medication" -> Icons.Rounded.Medication
    "graphic_eq" -> Icons.Rounded.GraphicEq
    "handshake" -> Icons.Rounded.Handshake
    "shield" -> Icons.Rounded.Shield
    "local_library", "school" -> Icons.Rounded.School
    "edit_note", "edit" -> Icons.Rounded.EditNote
    "restaurant_menu" -> Icons.Rounded.RestaurantMenu
    "star" -> Icons.Rounded.Star
    "shopping_bag", "shopping_cart" -> Icons.Rounded.ShoppingBag
    "directions_bus" -> Icons.Rounded.DirectionsBus
    "work" -> Icons.Rounded.Work
    "forum" -> Icons.Rounded.Forum
    "emoji_events" -> Icons.Rounded.EmojiEvents
    "abc" -> Icons.Rounded.Abc
    "search" -> Icons.Rounded.Search
    "view_module" -> Icons.Rounded.ViewModule
    "mic" -> Icons.Rounded.Mic
    "image" -> Icons.Rounded.Image
    "rule" -> Icons.Rounded.Rule
    "compare_arrows" -> Icons.Rounded.CompareArrows
    "translate" -> Icons.Rounded.Translate
    "sports_esports" -> Icons.Rounded.SportsEsports
    "local_fire_department", "whatshot" -> Icons.Rounded.LocalFireDepartment
    "hotel" -> Icons.Rounded.Hotel
    "support_agent" -> Icons.Rounded.SupportAgent
    "umbrella" -> Icons.Rounded.Umbrella
    else -> Icons.Rounded.AutoAwesome
}

@Composable
fun ScreenTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Navigate back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(Modifier.width(4.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun MiloAvatar(size: Dp = 64.dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.img_milo_mascot),
        contentDescription = "Milo, your friendly EnglishWorld owl coach",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(2.5.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f), CircleShape)
    )
}

@Composable
fun StatPill(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ListenButton(
    onPlay: () -> Unit,
    onSlowPlay: (() -> Unit)? = null,
    contentDescription: String = "Listen to English pronunciation",
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        FilledTonalIconButton(
            onClick = onPlay,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            modifier = Modifier.testTag("listen_button")
        ) {
            Icon(Icons.Rounded.VolumeUp, contentDescription = contentDescription)
        }
        if (onSlowPlay != null) {
            FilledTonalIconButton(
                onClick = onSlowPlay,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                ),
                modifier = Modifier.testTag("listen_slow_button")
            ) {
                Icon(Icons.Rounded.SlowMotionVideo, contentDescription = "Listen slowly")
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null && onAction != null) {
            Surface(
                onClick = onAction,
                color = Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                )
            }
        }
    }
}
