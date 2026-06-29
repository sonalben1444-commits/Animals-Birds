package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class Animal(
    val id: String,
    val emoji: String,
    val imageUrl: String,
    
    // Names
    val nameEn: String,
    val nameHi: String,
    val nameGu: String,
    
    // Scientific and Local Names
    val scientificName: String,
    val localNameEn: String,
    val localNameHi: String,
    val localNameGu: String,
    
    // Category & Lifestyle
    val category: String, // Birds, Wild Animals, Farm Animals, Pets, Sea Animals, Insects, Reptiles, Amphibians
    val lifestyle: String, // Wild, Domestic
    val diet: String,      // Herbivore, Carnivore, Omnivore
    
    // Details
    val eatEn: String,
    val eatHi: String,
    val eatGu: String,
    
    val liveEn: String,
    val liveHi: String,
    val liveGu: String,
    
    val lifespan: String,
    val size: String,
    val weight: String,
    val color: String,
    val speed: String,
    
    val babyNameEn: String,
    val babyNameHi: String,
    val babyNameGu: String,
    
    val groupNameEn: String,
    val groupNameHi: String,
    val groupNameGu: String,
    
    val conservationStatus: String, // LC, NT, VU, EN, CR, EW, EX
    val footprints: String,         // Footprint symbol/description
    
    // Flags
    val canFly: Boolean,
    val canSwim: Boolean,
    val isDangerous: Boolean,
    
    // Facts lists (Joined by pipe |)
    val interestingFactsEn: String,
    val interestingFactsHi: String,
    val interestingFactsGu: String,
    
    val funFactsEn: String,
    val funFactsHi: String,
    val funFactsGu: String,

    // Sounds
    val soundTranscriptionEn: String,
    val soundTranscriptionHi: String,
    val soundTranscriptionGu: String,
    val soundMimicText: String // e.g., "Roar!", "Chirp!", "Quack!"
) {
    fun getName(lang: String): String = when (lang) {
        "hi" -> nameHi
        "gu" -> nameGu
        else -> nameEn
    }

    fun getLocalName(lang: String): String = when (lang) {
        "hi" -> localNameHi
        "gu" -> localNameGu
        else -> localNameEn
    }

    fun getEat(lang: String): String = when (lang) {
        "hi" -> eatHi
        "gu" -> eatGu
        else -> eatEn
    }

    fun getLive(lang: String): String = when (lang) {
        "hi" -> liveHi
        "gu" -> liveGu
        else -> liveEn
    }

    fun getBabyName(lang: String): String = when (lang) {
        "hi" -> babyNameHi
        "gu" -> babyNameGu
        else -> babyNameEn
    }

    fun getGroupName(lang: String): String = when (lang) {
        "hi" -> groupNameHi
        "gu" -> groupNameGu
        else -> groupNameEn
    }

    fun getInterestingFacts(lang: String): List<String> {
        val raw = when (lang) {
            "hi" -> interestingFactsHi
            "gu" -> interestingFactsGu
            else -> interestingFactsEn
        }
        return raw.split("|").filter { it.isNotBlank() }
    }

    fun getFunFacts(lang: String): List<String> {
        val raw = when (lang) {
            "hi" -> funFactsHi
            "gu" -> funFactsGu
            else -> funFactsEn
        }
        return raw.split("|").filter { it.isNotBlank() }
    }

    fun getSoundTranscription(lang: String): String = when (lang) {
        "hi" -> soundTranscriptionHi
        "gu" -> soundTranscriptionGu
        else -> soundTranscriptionEn
    }
}
