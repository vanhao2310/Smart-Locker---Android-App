package com.hust.smart_locker.data.models.rq_rsp_object

data class LockCardRequest(
    val isLocked: Boolean // true = khóa thẻ, false = mở khóa thẻ
)

