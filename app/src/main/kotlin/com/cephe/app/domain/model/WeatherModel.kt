package com.cephe.app.domain.model

import androidx.annotation.StringRes
import com.cephe.app.R

enum class WeatherModel(
    val apiId: String,
    @param:StringRes val labelResId: Int,
) {
    ECMWF_IFS(
        apiId = "ecmwf_ifs",
        labelResId = R.string.model_ecmwf_ifs,
    ),
    ECMWF_AIFS(
        apiId = "ecmwf_aifs025_single",
        labelResId = R.string.model_ecmwf_aifs,
    ),
    GFS(
        apiId = "gfs_seamless",
        labelResId = R.string.model_gfs,
    ),
    ICON(
        apiId = "icon_seamless",
        labelResId = R.string.model_icon,
    );

    companion object {
        val ALL_MODELS: List<WeatherModel> = listOf(ECMWF_IFS, ECMWF_AIFS, GFS, ICON)
        val INITIAL_THREE: List<WeatherModel> = listOf(ECMWF_IFS, GFS, ICON)
    }
}
