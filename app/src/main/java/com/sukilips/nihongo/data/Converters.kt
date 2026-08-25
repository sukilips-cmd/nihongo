package com.sukilips.nihongo.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter fun listToString(list: List<String>?): String = list?.joinToString("\u0001") ?: ""
    @TypeConverter fun stringToList(s: String?): List<String> =
        if (s.isNullOrEmpty()) emptyList() else s.split("\u0001")
    @TypeConverter fun itemTypeToString(t: ItemType): String = t.name
    @TypeConverter fun stringToItemType(s: String): ItemType = ItemType.valueOf(s)
}
