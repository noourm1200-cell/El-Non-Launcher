package com.elnon.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elnon.launcher.data.DeviceStatus
import com.elnon.launcher.data.WidgetType
import com.elnon.launcher.ui.components.GlassSurface
import com.elnon.launcher.ui.components.IosWidgetCard
import com.elnon.launcher.ui.icons.Glyph
import com.elnon.launcher.ui.icons.IosGlyph
import com.elnon.launcher.ui.theme.LocalIsArabic
import com.elnon.launcher.ui.theme.strings
import com.elnon.launcher.ui.theme.widgetTitle

@Composable
fun WidgetPickerSheet(
    status: DeviceStatus,
    lowRamMode: Boolean,
    onDismiss: () -> Unit,
    onPick: (WidgetType) -> Unit
) {
    val s = strings()
    val isArabic = LocalIsArabic.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99000000))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        GlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.76f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {},
            cornerRadius = 30.dp,
            tintOverride = Color(0xF01C1E26),
            lowRamMode = lowRamMode
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.pickWidgetTitle, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    IosGlyph(Glyph.CLOSE, Color(0xCCFFFFFF), size = 20.dp, modifier = Modifier.clickable { onDismiss() })
                }
                Spacer(modifier = Modifier.height(14.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(WidgetType.entries) { type ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .clickable { onPick(type) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${widgetTitle(type, isArabic)}  (${type.spanX}×${type.spanY})",
                                    color = Color(0xE6FFFFFF),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text("+ ${s.addWidget}", color = Color(0xFF5AC8FA), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                            IosWidgetCard(
                                type = type,
                                status = status,
                                lowRamMode = lowRamMode,
                                isEditMode = false,
                                modifier = Modifier
                                    .fillMaxWidth(if (type.spanX == 2) 0.56f else 1f)
                                    .height(136.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
