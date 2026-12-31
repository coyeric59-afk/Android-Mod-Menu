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

bool aktifEfek=false;
int jalurEfek=0; //0 musuh,1 tim
int waktuEfek=0;
int skillTarget=10181;
bool pilihMusuh[23]={};
bool pilihTim[32]={};
const int ID_MUSUH[]={0,1,2,3,4,5,6,7,8,9,19,26,27,28,29,30,31,65,66,73,74,78,86};
const int LVL_MUSUH[]={4,4,3,4,4,4,4,4,4,3,3,3,3,3,3,3,3,3,6,3,3,3,3};
const int ID_TIM[]={10,11,12,13,14,15,16,18,20,21,22,23,24,25,33,34,35,37,38,40,42,43,44,45,46,47,68,69,71,72,87,88};
const int LVL_TIM[]={4,4,3,4,4,4,4,3,3,3,3,3,3,3,3,4,3,3,0,3,3,0,0,0,0,0,3,3,0,0,0,3};

jobjectArray GetFeatureList(JNIEnv *env, jobject context) {
    jobjectArray ret;
    const char *features[] = {
            OBFUSCATE("Category_Tambah Efek"),
            OBFUSCATE("Toggle_Aktifkan Tambah Efek"),
            OBFUSCATE("Spinner_Jalur_Ke Musuh (Debuff),Ke Tim (Buff)"),
            OBFUSCATE("Input_Skill Target ID"),
            OBFUSCATE("Category_Debuff Musuh"),
            OBFUSCATE("Toggle_0 Confusion"),
            OBFUSCATE("Toggle_1 Paralysis"),
            OBFUSCATE("Toggle_2 Blind/Darkness"),
            OBFUSCATE("Toggle_3 Poison"),
            OBFUSCATE("Toggle_4 Seal/SkillBind"),
            OBFUSCATE("Toggle_5 AttackDown"),
            OBFUSCATE("Toggle_6 DefenseDown"),
            OBFUSCATE("Toggle_7 Slowed"),
            OBFUSCATE("Toggle_8 EvasionDown?"),
            OBFUSCATE("Toggle_9 CriticalDown?"),
            OBFUSCATE("Toggle_19 DamageOverTime"),
            OBFUSCATE("Toggle_26 ResistanceDown 1"),
            OBFUSCATE("Toggle_27 ResistanceDown 2"),
            OBFUSCATE("Toggle_28 ResistanceDown 3"),
            OBFUSCATE("Toggle_29 ResistanceDown 4"),
            OBFUSCATE("Toggle_30 ResistanceDown 5"),
            OBFUSCATE("Toggle_31 ResistanceDown 6"),
            OBFUSCATE("Toggle_65 ???"),
            OBFUSCATE("Toggle_66 ???"),
            OBFUSCATE("Toggle_73 ???"),
            OBFUSCATE("Toggle_74 ???"),
            OBFUSCATE("Toggle_78 ???"),
            OBFUSCATE("Toggle_86 ???"),
            OBFUSCATE("Category_Buff Tim"),
            OBFUSCATE("Toggle_10 AttackUp"),
            OBFUSCATE("Toggle_11 DefenseUp"),
            OBFUSCATE("Toggle_12 SpeedUp"),
            OBFUSCATE("Toggle_13 EvasionUp"),
            OBFUSCATE("Toggle_14 CriticalUp"),
            OBFUSCATE("Toggle_15 ??? (AccuracyUp?)"),
            OBFUSCATE("Toggle_16 Status Immunity"),
            OBFUSCATE("Toggle_18 ??? (Invincible?)"),
            OBFUSCATE("Toggle_20 ResistanceUp 1"),
            OBFUSCATE("Toggle_21 ResistanceUp 2"),
            OBFUSCATE("Toggle_22 ResistanceUp 3"),
            OBFUSCATE("Toggle_23 ResistanceUp 4"),
            OBFUSCATE("Toggle_24 ResistanceUp 5"),
            OBFUSCATE("Toggle_25 ResistanceUp 6"),
            OBFUSCATE("Toggle_33 HP Regen"),
            OBFUSCATE("Toggle_34 Cooldown Halve"),
            OBFUSCATE("Toggle_35 Revive Once"),
            OBFUSCATE("Toggle_37 ???"),
            OBFUSCATE("Toggle_38 ???"),
            OBFUSCATE("Toggle_40 ???"),
            OBFUSCATE("Toggle_42 CP Regen"),
            OBFUSCATE("Toggle_43 EX ResistanceUp 1"),
            OBFUSCATE("Toggle_44 EX ResistanceUp 2"),
            OBFUSCATE("Toggle_45 EX ResistanceUp 3"),
            OBFUSCATE("Toggle_46 EX ResistanceUp 4"),
            OBFUSCATE("Toggle_47 EX ResistanceUp 5"),
            OBFUSCATE("Toggle_68 ???"),
            OBFUSCATE("Toggle_69 ???"),
            OBFUSCATE("Toggle_71 ???"),
            OBFUSCATE("Toggle_72 ???"),
            OBFUSCATE("Toggle_87 ???"),
            OBFUSCATE("Toggle_88 Damage Nullification"),
            OBFUSCATE("SeekBar_Waktu Efek (detik)_0_120"),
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
    if(param && il2cpp_string_new && aktifEfek && *(int*)((char*)param+0x10)==skillTarget){
        std::string efek,lvl;
        const int* ids = jalurEfek==0?ID_MUSUH:ID_TIM;
        const int* lvls = jalurEfek==0?LVL_MUSUH:LVL_TIM;
        bool* pilih = jalurEfek==0?pilihMusuh:pilihTim;
        int n = jalurEfek==0?23:32;
        for(int i=0;i<n;i++) if(pilih[i]){
            if(!efek.empty()){ efek+=","; lvl+=","; }
            efek+=std::to_string(ids[i]); lvl+=std::to_string(lvls[i]);
        }
        if(!efek.empty()){
            // script GG: aT=id(+0x10), efek aT+0x30=param+0x40 change_status, level +0x48, saklar aT+0xA0=param+0xB0 skill_target, +0xB4 effect_type
            *(void**)((char*)param+0x40)=il2cpp_string_new(efek.c_str());
            *(void**)((char*)param+0x48)=il2cpp_string_new(lvl.c_str());
            *(int*)((char*)param+0xB0)= jalurEfek==1?1:2;
            *(int*)((char*)param+0xB4)= jalurEfek==1?2:1;
            LOGI(OBFUSCATE("jalur %d efek %s lvl %s"),jalurEfek,efek.c_str(),lvl.c_str());
        }
    }
    return param;
}

void Changes(JNIEnv *env, jclass clazz, jobject obj, jint featNum, jstring featName, jint value, jlong Lvalue, jboolean boolean, jstring text) {
    // TANPA restore: matiin toggle tidak mengembalikan apa pun
    if(featNum==0) aktifEfek=boolean;
    else if(featNum==1) jalurEfek=value;
    else if(featNum==2){ if(text){ const char* s=env->GetStringUTFChars(text,nullptr); if(s){ skillTarget=atoi(s); env->ReleaseStringUTFChars(text,s);} } }
    else if(featNum>=3 && featNum<3+23) pilihMusuh[featNum-3]=boolean;
    else if(featNum>=3+23 && featNum<3+23+32) pilihTim[featNum-3-23]=boolean;
    else if(featNum==3+23+32) waktuEfek=value;
}

void hack_thread() {
    while (!isLibraryLoaded(targetLibName)) sleep(1);
#if defined(__aarch64__)
    void* handle=dlopen(targetLibName,RTLD_NOW);
    if(handle) il2cpp_string_new=(il2cpp_string_new_t)dlsym(handle,OBFUSCATE("il2cpp_string_new"));
    HOOK(targetLibName, "0x2C213C4", GetN17SkillParam, old_GetN17SkillParam);
#endif
    LOGI(OBFUSCATE("Done"));
}

__attribute__((constructor))
void lib_main() {
    std::thread(hack_thread).detach();
}
