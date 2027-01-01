
package com.vishingshield.ai.ui.screens.messages

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.vishingshield.ai.R
import com.vishingshield.ai.model.MessageRecord
import com.vishingshield.ai.model.MessageType
import com.vishingshield.ai.model.group
import com.vishingshield.ai.model.sampleMessages
import com.vishingshield.ai.ui.components.DayGroupedList
import com.vishingshield.ai.ui.components.EmptyState
import com.vishingshield.ai.ui.components.FilterChipRow
import com.vishingshield.ai.ui.components.MessageListItem
import com.vishingshield.ai.ui.components.ProfileButton
import com.vishingshield.ai.ui.components.ScreenContainer

// ============================================================
// Message filters
// ============================================================

private enum class MessageFilter(
    @StringRes val labelRes: Int,
    val matches: (MessageRecord) -> Boolean
) {
    All(
        R.string.filter_all,
        { true }
    ),

    Unread(
        R.string.filter_unread,
        { !it.isRead }
    ),

    Numbers(
        R.string.filter_numbers,
        {
            it.type != MessageType.Analysis &&
                    it.type != MessageType.Privacy
        }
    ),

    Recordings(
        R.string.filter_recordings,
        { it.type == MessageType.Analysis }
    )
}

// ============================================================
// Messages screen
// ============================================================

@Composable
fun MessagesScreen(
    messages: List<MessageRecord> = sampleMessages,
    onMessageClick: (MessageRecord) -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    // Keep the selected filter when the screen is recreated.
    var selectedFilter by rememberSaveable {
        mutableStateOf(MessageFilter.All)
    }

    // Show the newest messages first, then apply the selected filter.
    val visibleMessages = messages
        .sortedByDescending { it.timestamp }
        .filter { selectedFilter.matches(it) }

    ScreenContainer(
        title = stringResource(R.string.title_messages),
        actions = {
            ProfileButton(onClick = onProfileClick)
        }
    ) {
        FilterChipRow(
            items = MessageFilter.entries,
            selected = selectedFilter,
            label = {
                stringResource(it.labelRes)
            },
            onSelect = {
                selectedFilter = it
            }
        )

        Box(
            modifier = Modifier.weight(1f)
        ) {
            if (visibleMessages.isEmpty()) {
                EmptyState(
                    text = stringResource(
                        when (selectedFilter) {
                            MessageFilter.All ->
                                R.string.empty_messages_all

                            MessageFilter.Unread ->
                                R.string.empty_messages_unread

                            MessageFilter.Numbers ->
                                R.string.empty_messages_numbers

                            MessageFilter.Recordings ->
                                R.string.empty_messages_recordings
                        }
                    )
                )
            } else {
                DayGroupedList(
                    entries = visibleMessages,
                    groupOf = { it.group() },
                    key = { it.id }
                ) { message ->
                    MessageListItem(
                        message = message,
                        onClick = {
                            onMessageClick(message)
                        }
                    )
                }
            }
        }
    }
}

// ============================================================
// Preview
// ============================================================

@Preview(
    showBackground = true,
    widthDp = 412,
    heightDp = 917
)
@Composable
private fun MessagesScreenPreview() {
    MessagesScreen()
}
