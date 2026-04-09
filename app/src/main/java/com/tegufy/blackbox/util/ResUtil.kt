package com.tegufy.blackbox.util

import androidx.annotation.StringRes
import com.tegufy.blackbox.app.App


fun getString(@StringRes id:Int,vararg arg:String):String{
    if(arg.isEmpty()){
        return App.getContext().getString(id)
    }
    return App.getContext().getString(id,*arg)
}

