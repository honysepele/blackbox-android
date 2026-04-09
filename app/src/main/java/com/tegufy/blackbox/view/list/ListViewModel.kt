package com.tegufy.blackbox.view.list

import androidx.lifecycle.MutableLiveData
import com.tegufy.blackbox.bean.InstalledAppBean
import com.tegufy.blackbox.data.AppsRepository
import com.tegufy.blackbox.view.base.BaseViewModel


class ListViewModel(private val repo: AppsRepository) : BaseViewModel() {

    val appsLiveData = MutableLiveData<List<InstalledAppBean>>()

    val loadingLiveData = MutableLiveData<Boolean>()

    fun previewInstalledList() {
        launchOnUI { repo.previewInstallList() }
    }

    fun getInstallAppList(userID: Int) {
        launchOnUI { repo.getInstalledAppList(userID, loadingLiveData, appsLiveData) }
    }
}
