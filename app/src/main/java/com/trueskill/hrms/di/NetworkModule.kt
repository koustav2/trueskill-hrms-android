package com.trueskill.hrms.di

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.trueskill.hrms.BuildConfig
import com.trueskill.hrms.core.network.AuthInterceptor
import com.trueskill.hrms.core.network.TokenAuthenticator
import com.trueskill.hrms.feature.auth.data.remote.AuthApi
import com.trueskill.hrms.feature.profile.data.remote.ProfileApi
import com.trueskill.hrms.feature.leave.data.remote.LeaveApi
import com.trueskill.hrms.feature.attendance.data.AttendanceApi
import com.trueskill.hrms.feature.tasks.data.TasksApi
import com.trueskill.hrms.feature.salary.data.SalaryApi
import com.trueskill.hrms.feature.notices.data.NoticesApi
import com.trueskill.hrms.feature.tour.data.TourApi
import com.trueskill.hrms.feature.advance.data.AdvanceApi
import com.trueskill.hrms.feature.admin.data.AdminApi
import com.trueskill.hrms.feature.documents.data.DocumentsApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        coerceInputValues = true
    }

    @Provides
    @Singleton
    fun provideOkHttp(
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator,
    ): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
            else HttpLoggingInterceptor.Level.NONE
        }
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .authenticator(tokenAuthenticator)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, json: Json): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideProfileApi(retrofit: Retrofit): ProfileApi = retrofit.create(ProfileApi::class.java)

    @Provides
    @Singleton
    fun provideLeaveApi(retrofit: Retrofit): LeaveApi = retrofit.create(LeaveApi::class.java)

    @Provides
    @Singleton
    fun provideAttendanceApi(retrofit: Retrofit): AttendanceApi = retrofit.create(AttendanceApi::class.java)

    @Provides
    @Singleton
    fun provideTasksApi(retrofit: Retrofit): TasksApi = retrofit.create(TasksApi::class.java)

    @Provides
    @Singleton
    fun provideSalaryApi(retrofit: Retrofit): SalaryApi = retrofit.create(SalaryApi::class.java)

    @Provides
    @Singleton
    fun provideNoticesApi(retrofit: Retrofit): NoticesApi = retrofit.create(NoticesApi::class.java)

    @Provides
    @Singleton
    fun provideTourApi(retrofit: Retrofit): TourApi = retrofit.create(TourApi::class.java)

    @Provides
    @Singleton
    fun provideAdvanceApi(retrofit: Retrofit): AdvanceApi = retrofit.create(AdvanceApi::class.java)

    @Provides
    @Singleton
    fun provideAdminApi(retrofit: Retrofit): AdminApi = retrofit.create(AdminApi::class.java)

    @Provides
    @Singleton
    fun provideDocumentsApi(retrofit: Retrofit): DocumentsApi = retrofit.create(DocumentsApi::class.java)
}
