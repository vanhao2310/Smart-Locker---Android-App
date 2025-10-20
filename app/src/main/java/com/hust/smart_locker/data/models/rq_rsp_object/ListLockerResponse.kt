package com.hust.smart_locker.data.models.rq_rsp_object

import com.hust.smart_locker.data.models.Locker

data class ListLockerResponse(
    val lockers: List<Locker>
)

