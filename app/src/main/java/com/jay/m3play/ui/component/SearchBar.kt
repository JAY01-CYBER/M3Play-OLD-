/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.component

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopSearch(
    query: TextFieldValue,
    onQueryChange: (TextFieldValue) -> Unit,
    onSearch: (String) -> Unit,
    active: Boolean,
    onActiveChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    focusRequester: FocusRequester = remember { FocusRequester() },
    content: @Composable ColumnScope.() -> Unit,
) {
    val textFieldState = rememberTextFieldState(initialText = query.text)
    val searchBarState = rememberSearchBarState(
        initialValue = if (active) SearchBarValue.Expanded else SearchBarValue.Collapsed
    )

    // Keep the Material TextFieldState in sync with the caller's TextFieldValue.
    LaunchedEffect(query.text) {
        if (textFieldState.text.toString() != query.text) {
            textFieldState.setTextAndPlaceCursorAtEnd(query.text)
        }
    }

    // Report user edits back to the caller.
    LaunchedEffect(textFieldState) {
        snapshotFlow {
            TextFieldValue(
                text = textFieldState.text.toString(),
                selection = textFieldState.selection,
            )
        }.collect { value ->
            if (value.text != query.text || value.selection != query.selection) {
                onQueryChange(value)
            }
        }
    }

    // Keep the Material SearchBarState in sync with the caller's expanded flag.
    LaunchedEffect(active) {
        if (active) {
            if (searchBarState.targetValue != SearchBarValue.Expanded) {
                searchBarState.animateToExpanded()
            }
        } else {
            if (searchBarState.targetValue != SearchBarValue.Collapsed) {
                searchBarState.animateToCollapsed()
            }
        }
    }

    // Report Material expand/collapse gestures back to the caller.
    LaunchedEffect(searchBarState) {
        snapshotFlow { searchBarState.targetValue }.collect { value ->
            val expanded = value == SearchBarValue.Expanded
            if (expanded != active) {
                onActiveChange(expanded)
            }
        }
    }

    val inputField: @Composable (Modifier) -> Unit = { fieldModifier ->
        SearchBarDefaults.InputField(
            textFieldState = textFieldState,
            searchBarState = searchBarState,
            onSearch = onSearch,
            modifier = fieldModifier,
            enabled = enabled,
            placeholder = placeholder,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
        )
    }

    SearchBar(
        state = searchBarState,
        inputField = {
            inputField(if (active) Modifier else Modifier.focusRequester(focusRequester))
        },
        modifier = modifier.windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Top)),
    )

    if (active) {
        ExpandedFullScreenSearchBar(
            state = searchBarState,
            inputField = { inputField(Modifier.focusRequester(focusRequester)) },
        ) {
            content()
        }
    }
}

// Measurement specs
val InputFieldHeight = 48.dp
val SearchBarIconOffsetX: Dp = 4.dp
