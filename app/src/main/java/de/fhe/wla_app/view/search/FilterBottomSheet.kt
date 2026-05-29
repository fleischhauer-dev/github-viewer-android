package de.fhe.wla_app.view.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ModalBottomSheetDefaults
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.fhe.wla_app.utils.HelperFunctions
import de.fhe.wla_app.utils.HelperFunctions.HeightSpacer
import de.fhe.wla_app.utils.HelperFunctions.WidthSpacer
import de.fhe.wla_app.utils.enums.SortOption

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
    isSheetOpen: Boolean,
    closeSheet: () -> Unit,
    selectedSortOption: SortOption?,
    applySelectedSortOption: (SortOption?) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var currentSortOption by remember {
        mutableStateOf(selectedSortOption)
    }

    if (isSheetOpen) {
        ModalBottomSheet(
            onDismissRequest = { closeSheet() },
            sheetState = sheetState,
            containerColor = Color(0xff34384b),
            dragHandle = {
                BottomSheetDefaults.DragHandle(
                    color = Color(0xffd9d9d9),
                    modifier = Modifier.width(48.dp)
                )
            },
            scrimColor = Color(0xcc000000)
        ) {
            Column(
                modifier = Modifier
                    .wrapContentHeight()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 40.dp)
            ) {
                FilterHeader()
                HeightSpacer(height = 56.dp)
                SortOptionsList(
                    currentSortOption = currentSortOption,
                    onOptionSelected = { selectedOption ->
                        currentSortOption = if (currentSortOption == selectedOption) null else selectedOption
                    }
                )
                HeightSpacer(height = 56.dp)
                FilterActions(
                    closeSheet = closeSheet,
                    currentSortOption = currentSortOption,
                    applySelectedSortOption = applySelectedSortOption
                )
            }
        }
    }
}

@Composable
private fun FilterHeader() {
    Text(
        text = "Filter",
        fontSize = 36.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White
    )
}

@Composable
private fun SortOptionsList(
    currentSortOption: SortOption?,
    onOptionSelected: (SortOption) -> Unit
) {
    SortOption.values().forEachIndexed { index, option ->
        if (index != 0) {
            HeightSpacer(height = 24.dp)
        }

        SortOptionRow(
            option = option,
            isChecked = currentSortOption == option,
            onOptionSelected = onOptionSelected
        )
    }
}

@Composable
private fun SortOptionRow(
    option: SortOption,
    isChecked: Boolean,
    onOptionSelected: (SortOption) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = option.displayName,
            fontSize = 16.sp,
            color = Color.White
        )

        SortSwitch(isChecked = isChecked, onCheckedChange = { onOptionSelected(option) })
    }
}

@Composable
private fun SortSwitch(isChecked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val borderColor = Color(0xff60ddff)
    val switchLightBlue = Color(0xff34bee1)
    val thumbContentColor = if (isChecked) Color.White else switchLightBlue

    Switch(
        checked = isChecked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedBorderColor = borderColor,
            checkedTrackColor = switchLightBlue,
            uncheckedBorderColor = borderColor,
            uncheckedTrackColor = Color.Transparent,
            checkedThumbColor = Color.Transparent,
            uncheckedThumbColor = Color.Transparent
        ),
        modifier = Modifier.size(width = 40.dp, height = 24.dp),
        thumbContent = {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(
                        color = thumbContentColor,
                        shape = CircleShape
                    )
            )
        }
    )
}

@Composable
private fun FilterActions(
    closeSheet: () -> Unit,
    currentSortOption: SortOption?,
    applySelectedSortOption: (SortOption?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val buttonHeight = 38.dp

        FilterButton(
            text = "Apply",
            backgroundColor = Color(0xff34bee1),
            textColor = Color.White,
            onClick = {
                closeSheet()
                applySelectedSortOption(currentSortOption)
            },
            modifier = Modifier
                .weight(1f)
                .height(buttonHeight)
        )

        WidthSpacer(width = 16.dp)

        FilterButton(
            text = "Cancel",
            backgroundColor = Color(0xffcbfcfd),
            textColor = Color(0xff2b2d34),
            onClick = closeSheet,
            modifier = Modifier
                .weight(1f)
                .height(buttonHeight)
        )
    }
}

@Composable
private fun FilterButton(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.background(
            color = backgroundColor,
            shape = RoundedCornerShape(12.dp)
        ),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
    ) {
        Text(text = text, fontSize = 16.sp, color = textColor)
    }
}

@Preview(
    showBackground = true
)
@Composable
fun FilterBottomSheetPreview() {
    val isSheetOpen = true
    val selectedSortOption: SortOption? = SortOption.STARS

    FilterBottomSheet(
        isSheetOpen = isSheetOpen,
        closeSheet = {},
        selectedSortOption = selectedSortOption,
        applySelectedSortOption = {}
    )
}