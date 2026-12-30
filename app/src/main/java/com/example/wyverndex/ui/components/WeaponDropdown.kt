package com.example.wyverndex.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.wyverndex.ui.theme.*

val monsterHunterWeapons = listOf(
    "Great Sword",
    "Long Sword",
    "Sword & Shield",
    "Dual Blades",
    "Hammer",
    "Hunting Horn",
    "Lance",
    "Gunlance",
    "Switch Axe",
    "Charge Blade",
    "Insect Glaive",
    "Light Bowgun",
    "Heavy Bowgun",
    "Bow"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeaponDropdown(
    selectedWeapon: String,
    onWeaponSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Senjata Favorit"
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedWeapon,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = WyvernGold,
                unfocusedBorderColor = TextMuted,
                focusedLabelColor = WyvernGold,
                unfocusedLabelColor = TextMuted,
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextWhite
            ),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            monsterHunterWeapons.forEach { weapon ->
                DropdownMenuItem(
                    text = { Text(weapon) },
                    onClick = {
                        onWeaponSelected(weapon)
                        expanded = false
                    }
                )
            }
        }
    }
}
