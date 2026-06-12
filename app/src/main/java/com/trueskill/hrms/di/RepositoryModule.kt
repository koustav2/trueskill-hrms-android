package com.trueskill.hrms.di

import com.trueskill.hrms.feature.admin.data.AdminRepositoryImpl
import com.trueskill.hrms.feature.admin.domain.AdminRepository
import com.trueskill.hrms.feature.advance.data.AdvanceRepositoryImpl
import com.trueskill.hrms.feature.advance.domain.AdvanceRepository
import com.trueskill.hrms.feature.documents.data.DocumentsRepositoryImpl
import com.trueskill.hrms.feature.documents.domain.DocumentsRepository
import com.trueskill.hrms.feature.attendance.data.AttendanceRepositoryImpl
import com.trueskill.hrms.feature.attendance.domain.AttendanceRepository
import com.trueskill.hrms.feature.auth.data.repository.AuthRepositoryImpl
import com.trueskill.hrms.feature.auth.domain.repository.AuthRepository
import com.trueskill.hrms.feature.leave.data.repository.LeaveRepositoryImpl
import com.trueskill.hrms.feature.leave.domain.repository.LeaveRepository
import com.trueskill.hrms.feature.notices.data.NoticesRepositoryImpl
import com.trueskill.hrms.feature.notices.domain.NoticesRepository
import com.trueskill.hrms.feature.profile.data.repository.ProfileRepositoryImpl
import com.trueskill.hrms.feature.profile.domain.repository.ProfileRepository
import com.trueskill.hrms.feature.salary.data.SalaryRepositoryImpl
import com.trueskill.hrms.feature.salary.domain.SalaryRepository
import com.trueskill.hrms.feature.tasks.data.TasksRepositoryImpl
import com.trueskill.hrms.feature.tasks.domain.TasksRepository
import com.trueskill.hrms.feature.tour.data.TourRepositoryImpl
import com.trueskill.hrms.feature.tour.domain.TourRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(impl: ProfileRepositoryImpl): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindLeaveRepository(impl: LeaveRepositoryImpl): LeaveRepository

    @Binds
    @Singleton
    abstract fun bindAttendanceRepository(impl: AttendanceRepositoryImpl): AttendanceRepository

    @Binds
    @Singleton
    abstract fun bindTasksRepository(impl: TasksRepositoryImpl): TasksRepository

    @Binds
    @Singleton
    abstract fun bindSalaryRepository(impl: SalaryRepositoryImpl): SalaryRepository

    @Binds
    @Singleton
    abstract fun bindNoticesRepository(impl: NoticesRepositoryImpl): NoticesRepository

    @Binds
    @Singleton
    abstract fun bindTourRepository(impl: TourRepositoryImpl): TourRepository

    @Binds
    @Singleton
    abstract fun bindAdvanceRepository(impl: AdvanceRepositoryImpl): AdvanceRepository

    @Binds
    @Singleton
    abstract fun bindAdminRepository(impl: AdminRepositoryImpl): AdminRepository

    @Binds
    @Singleton
    abstract fun bindDocumentsRepository(impl: DocumentsRepositoryImpl): DocumentsRepository
}
