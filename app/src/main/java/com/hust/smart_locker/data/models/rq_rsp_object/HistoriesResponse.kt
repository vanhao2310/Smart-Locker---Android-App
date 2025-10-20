package com.hust.smart_locker.data.models.rq_rsp_object

import com.google.gson.annotations.SerializedName
import com.hust.smart_locker.data.models.History

data class HistoriesResponse(
    @SerializedName("logs")
    val histories: List<History>
)