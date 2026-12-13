package com.example.data.local

import androidx.room.TypeConverter
import com.example.model.HospitalFacility
import com.example.model.RouteStep
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

/** Stores small nested lists as JSON text columns. Enums are handled natively by Room. */
class Converters {

  private val moshi = Moshi.Builder().build()

  private val stringList: JsonAdapter<List<String>> =
    moshi.adapter(Types.newParameterizedType(List::class.java, String::class.java))
  private val facilityList: JsonAdapter<List<HospitalFacility>> =
    moshi.adapter(Types.newParameterizedType(List::class.java, HospitalFacility::class.java))
  private val routeStepList: JsonAdapter<List<RouteStep>> =
    moshi.adapter(Types.newParameterizedType(List::class.java, RouteStep::class.java))

  @TypeConverter fun fromStringList(value: List<String>): String = stringList.toJson(value)

  @TypeConverter
  fun toStringList(value: String): List<String> = stringList.fromJson(value).orEmpty()

  @TypeConverter fun fromFacilities(value: List<HospitalFacility>): String = facilityList.toJson(value)

  @TypeConverter
  fun toFacilities(value: String): List<HospitalFacility> = facilityList.fromJson(value).orEmpty()

  @TypeConverter fun fromRouteSteps(value: List<RouteStep>): String = routeStepList.toJson(value)

  @TypeConverter
  fun toRouteSteps(value: String): List<RouteStep> = routeStepList.fromJson(value).orEmpty()
}
