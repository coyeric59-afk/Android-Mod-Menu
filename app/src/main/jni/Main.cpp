#include <list>
#include <vector>
#include <cstring>
#include <pthread.h>
#include <thread>
#include <string>
#include <jni.h>
#include <unistd.h>
#include <fstream>
#include <iostream>
#include <dlfcn.h>
#include <map>
#include "Includes/Logger.h"
#include "Includes/obfuscate.h"
#include "Includes/Utils.hpp"
#include "Menu/Menu.hpp"
#include "Menu/Jni.hpp"
#include "Includes/Macros.h"
#include "dobby.h"

bool buffTim=false, buffDiri=false;
int efekPilihan=5;      // index ke EFEK, default 33 HP Regen
int levelEfek=3;
const int EFEK[]={11,12,13,14,15,33,34,35,37,42,68,69,88};

jobjectArray GetFeatureList(JNIEnv *env, jobject context) {
    jobjectArray ret;
    const char *features[] = {
            OBFUSCATE("Category_Buff Efek"),
            OBFUSCATE("Toggle_Buff Satu Tim"),
            OBFUSCATE("Toggle_Buff Diri Sendiri"),
            OBFUSCATE("Spinner_Pilih Efek_11 DefenseUp,12 SpeedUp,13 EvasionUp,14 CriticalUp,15 Efek15,33 HP Regen,34 Cooldown Halve,35 Revive Once,37 Efek37,42 CP Regen,68 Efek68,69 Efek69,88 Damage Nullification"),
            OBFUSCATE("SeekBar_Level Efek_0_5"),
    };
    int Total_Feature = (sizeof features / sizeof features[0]);
    ret = (jobjectArray) env->NewObjectArray(Total_Feature, env->FindClass(OBFUSCATE("java/lang/String")), env->NewStringUTF(""));
    for (int i = 0; i < Total_Feature; i++)
        env->SetObjectArrayElement(ret, i, env->NewStringUTF(features[i]));
    return (ret);
}

#define targetLibName OBFUSCATE("libil2cpp.so")

typedef void* (*il2cpp_string_new_t)(const char*);
static il2cpp_string_new_t il2cpp_string_new=nullptr;

void* (*old_GetN17SkillParam)(void* thiz);
void* GetN17SkillParam(void* thiz){
    void* param=old_GetN17SkillParam(thiz);
    if(param && il2cpp_string_new && (buffTim||buffDiri)){
        std::string efek=std::to_string(EFEK[efekPilihan]);
        std::string lvl=std::to_string(levelEfek);
        if(buffTim){
            *(void**)((char*)param+0x50)=il2cpp_string_new(efek.c_str());
            *(int*)((char*)param+0x58)=levelEfek;
        }
        if(buffDiri){
            *(void**)((char*)param+0x60)=il2cpp_string_new(efek.c_str());
            *(void**)((char*)param+0x68)=il2cpp_string_new(lvl.c_str());
        }
        LOGI(OBFUSCATE("efek %s lvl %s"),efek.c_str(),lvl.c_str());
    }
    return param;
}

void Changes(JNIEnv *env, jclass clazz, jobject obj, jint featNum, jstring featName, jint value, jlong Lvalue, jboolean boolean, jstring text) {
    switch (featNum) {
        case 0: buffTim=boolean; break;
        case 1: buffDiri=boolean; break;
        case 2: efekPilihan=value; break;
        case 3: levelEfek=value; break;
        default: break;
    }
}

void hack_thread() {
    while (!isLibraryLoaded(targetLibName)) {
        sleep(1);
    }
#if defined(__aarch64__)
    void* handle=dlopen(targetLibName,RTLD_NOW);
    if(handle) il2cpp_string_new=(il2cpp_string_new_t)dlsym(handle,OBFUSCATE("il2cpp_string_new"));
    HOOK(targetLibName, "0x2C213C4", GetN17SkillParam, old_GetN17SkillParam);
#endif
    LOGI(OBFUSCATE("Done"));
}

__attribute__((constructor))
void lib_main() {
    // TES: thread dimatiin dulu
    // std::thread(hack_thread).detach();
}
