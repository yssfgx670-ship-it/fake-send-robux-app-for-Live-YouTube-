package com.example.model

enum class TransactionType {
    ADD_FAKE_ROBUX,
    SET_BALANCE,
    SEND_FAKE_ROBUX
}

data class FakeTransaction(
    val id: String,
    val type: TransactionType,
    val amount: Long,
    val recipient: String,
    val note: String,
    val avatarColorIndex: Int,
    val timestampMillis: Long,
    val deductedFromBalance: Boolean
)

data class PrankPresetFriend(
    val handle: String,
    val colorIndex: Int
)

val DefaultPresetFriends = listOf(
    PrankPresetFriend("@BloxMaster99", 0),
    PrankPresetFriend("@PixelQueen", 1),
    PrankPresetFriend("@ObbySpeedster", 2),
    PrankPresetFriend("@MegaBuilder", 3)
)
