package com.hust.smart_locker.data.models

import android.os.Parcel
import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

@Parcelize
@Entity(tableName = "lockers")
data class Locker(
    @PrimaryKey val id: String,
    val location: String,
    val status: String,
    @SerializedName("connection_status") val connectionStatus: String,
    @SerializedName("user_use") val userUse: Int?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
) : Parcelable

