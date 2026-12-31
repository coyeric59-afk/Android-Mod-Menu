
#include <jni.h>
#include <dlfcn.h>
#include <cstring>
#include <string>
#include <pthread.h>
#include <android/log.h>
#include <unistd.h>
#include <cstdio>
#include "Includes/Logger.h"
#include "Includes/obfuscate.h"
#include "Menu/Menu.hpp"
#include "Menu/Jni.hpp"
#include "Includes/Macros.h"


static bool isLibraryLoaded(const char* name){
    FILE* f=fopen("/proc/self/maps","r");
    if(!f) return false;
    char line[512]; bool found=false;
    while(fgets(line,sizeof(line),f)){ if(strstr(line,name)){found=true;break;} }
    fclose(f); return found;
}

// ===== data dari dump.cs =====
// N17ActiveSkillLevelParam: id 0x10, change_status 0x40, change_status_level 0x48,
// local_change_status 0x50, local_change_status_level 0x58 (INT!),
// recieve_change_status 0x60, recieve_change_status_level 0x68
#define RVA_GetN17SkillParam 0x2C213C4

bool buffTim=false, buffDiri=false;
int efekPilihan=33;      // index dipetakan di bawah
int levelEfek=3;
const int EFEK[]={11,12,13,14,15,33,34,35,37,42,68,69,88};

typedef void* (*il2cpp_string_new_t)(const char*);
static il2cpp_string_new_t il2cpp_string_new=nullptr;

static void* (*orig_GetN17SkillParam)(void* thiz);
static void* hook_GetN17SkillParam(void* thiz){
    void* param=orig_GetN17SkillParam(thiz);
    if(param && il2cpp_string_new && (buffTim||buffDiri)){
        int id=*(int*)((char*)param+0x10);
        std::string efek=std::to_string(EFEK[efekPilihan]);
        std::string lvl=std::to_string(levelEfek);
        if(buffTim){ // satu tim
            *(void**)((char*)param+0x50)=il2cpp_string_new(efek.c_str());
            *(int*)((char*)param+0x58)=levelEfek;
        }
        if(buffDiri){ // diri sendiri
            *(void**)((char*)param+0x60)=il2cpp_string_new(efek.c_str());
            *(void**)((char*)param+0x68)=il2cpp_string_new(lvl.c_str());
        }
        LOGI("skill %d efek %s lvl %s",id,efek.c_str(),lvl.c_str());
    }
    return param;
}

void Changes(JNIEnv *env,jclass clazz,jobject obj,jint featNum,jstring featName,jint value,jboolean boolean,jstring str){
    switch(featNum){
        case 1: buffTim=boolean; break;
        case 2: buffDiri=boolean; break;
        case 3: efekPilihan=value; break;
        case 4: levelEfek=value; break;
    }
}

jobjectArray GetFeatureList(JNIEnv *env,jobject context){
    jobjectArray ret;
    const char *features[]={
        OBFUSCATE("Category_Buff Efek"),
        OBFUSCATE("1_Toggle_Buff Satu Tim (local)"),
        OBFUSCATE("2_Toggle_Buff Diri Sendiri (receive)"),
        OBFUSCATE("3_Spinner_Pilih Efek_11 DefenseUp,12 SpeedUp,13 EvasionUp,14 CriticalUp,15 ???,33 HP Regen,34 Cooldown Halve,35 Revive Once,37 ???,42 CP Regen,68 ???,69 ???,88 Damage Nullification"),
        OBFUSCATE("4_SeekBar_Level Efek_0_5"),
    };
    int Total_Feature=(sizeof features/sizeof features[0]);
    ret=(jobjectArray)env->NewObjectArray(Total_Feature,env->FindClass(OBFUSCATE("java/lang/String")),env->NewStringUTF(""));
    for(int i=0;i<Total_Feature;i++) env->SetObjectArrayElement(ret,i,env->NewStringUTF(features[i]));
    return ret;
}

void *hack_thread(void*){
    while(!isLibraryLoaded(OBFUSCATE("libil2cpp.so"))) sleep(1);
    void* handle=dlopen(OBFUSCATE("libil2cpp.so"),RTLD_NOW);
    il2cpp_string_new=(il2cpp_string_new_t)dlsym(handle,OBFUSCATE("il2cpp_string_new"));
    HOOK(OBFUSCATE("libil2cpp.so"),RVA_GetN17SkillParam,hook_GetN17SkillParam,orig_GetN17SkillParam);
    LOGI(OBFUSCATE("hook GetN17SkillParam ok, string_new=%p"),(void*)il2cpp_string_new);
    return nullptr;
}

__attribute__((constructor)) void lib_main(){
    pthread_t ptid; pthread_create(&ptid,nullptr,hack_thread,nullptr);
}
