package com.tegufy.blackbox.util

import com.tegufy.blackbox.data.AppsRepository
import com.tegufy.blackbox.data.FakeLocationRepository
import com.tegufy.blackbox.data.GmsRepository

import com.tegufy.blackbox.view.apps.AppsFactory
import com.tegufy.blackbox.view.fake.FakeLocationFactory
import com.tegufy.blackbox.view.gms.GmsFactory
import com.tegufy.blackbox.view.list.ListFactory



object InjectionUtil {

    private val appsRepository = AppsRepository()



    private val gmsRepository = GmsRepository()

    private val fakeLocationRepository = FakeLocationRepository()

    fun getAppsFactory() : AppsFactory {
        return AppsFactory(appsRepository)
    }

    fun getListFactory(): ListFactory {
        return ListFactory(appsRepository)
    }


    fun getGmsFactory():GmsFactory{
        return GmsFactory(gmsRepository)
    }

    fun getFakeLocationFactory():FakeLocationFactory{
        return FakeLocationFactory(fakeLocationRepository)
    }
}