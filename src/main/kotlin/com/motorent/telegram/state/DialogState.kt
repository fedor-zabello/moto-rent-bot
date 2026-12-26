package com.motorent.telegram.state

enum class DialogState {
    MAIN_MENU,

    // Rental scenario
    SELECT_MOTORCYCLE,
    SELECT_START_DATE,
    SELECT_END_DATE,
    CONFIRM_BOOKING,
    WAITING_FOR_CONTACT,
    BOOKING_COMPLETED,

    // Partner application scenario
    ENTER_NAME,
    ENTER_PHONE,
    ENTER_BRAND,
    ENTER_MODEL,
    ENTER_YEAR,
    ENTER_CITY,
    ENTER_DESCRIPTION,
    UPLOAD_PHOTOS,
    CONFIRM_APPLICATION,
    APPLICATION_COMPLETED,
}
