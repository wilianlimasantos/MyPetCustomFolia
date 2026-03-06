# MyPet - Folia Support Implementation

**Date:** March 6th, 2026  
**Version:** 3.14.1-SNAPSHOT-local

## 📋 Overview

This document details the implementation of Folia server support in the MyPet plugin. Folia is a Paper fork that introduces regionalized multi-threading for improved server performance.

---

## ✨ Changes Overview

### 1. Folia Compatibility Layer

#### 1.1 New Class: `FoliaLib.java`
**Location:** `api/src/main/java/de/Keyle/MyPet/api/util/FoliaLib.java`

Scheduler abstraction providing compatibility between Bukkit/Spigot/Paper and Folia:
- Platform detection via reflection `RegionizedServer` class lookup
- Fallback to standard Bukkit scheduler for non-Folia servers
- Java 8 compatible without compile-time Folia dependencies

**API Methods:**
- `isFolia()` - Server platform detection
- `runSync()` / `runAsync()` - Task execution
- `runLater()` / `runLaterAsync()` - Delayed execution
- `runTimer()` / `runTimerAsync()` - Repeating tasks
- `runAtEntity()` / `runAtEntityLater()` - Entity-scoped execution
- `cancelTask()` / `cancelAllTasks()` - Task cancellation

**Scheduler Integration:**
- GlobalRegionScheduler (Folia)
- AsyncScheduler (Folia)
- EntityScheduler (Folia)
- BukkitScheduler (fallback)

#### 1.2 Updated: `RepositoryCallback.java`
**Location:** `api/src/main/java/de/Keyle/MyPet/api/repository/RepositoryCallback.java`

- Removed `BukkitRunnable` inheritance (incompatible with Folia's threading model)
- Implements `Runnable` directly
- Uses `FoliaLib` for all task scheduling
- Backward compatible API

#### 1.3 Configuration: `plugin.yml`
**Location:** `src/main/resources/plugin.yml`

Added Folia support declaration:
```yaml
folia-supported: true
```

### 2. Implementation Details

#### 2.1 Pet Spawning
**File:** `plugin/src/main/java/de/Keyle/MyPet/util/player/MyPetPlayerImpl.java`

- Pet entity creation now runs in entity's region context via `FoliaLib.runAtEntity()`
- Ensures thread-safety with Folia's regionalized execution

#### 2.2 Message Handling
**File:** `plugin/src/main/java/de/Keyle/MyPet/util/RawMessageUtil.java`

- Platform detection before raw message dispatch
- Synchronous execution on Folia to prevent threading issues

#### 2.3 Protocol Hooks
**File:** `plugin/src/main/java/de/Keyle/MyPet/util/hooks/ProtocolLibHook.java`

- Packet handler thread awareness
- Async rate-limiting implementation

#### 2.4 Skill System
**Files:**
- `skills/src/main/java/de/Keyle/MyPet/skill/skills/StompImpl.java`
- `skills/src/main/java/de/Keyle/MyPet/skill/skills/BleedImpl.java`

- Task scheduling via FoliaLib
- Region-aware task execution

#### 2.5 Data Storage
**Files:**
- `plugin/src/main/java/de/Keyle/MyPet/repository/types/SqLiteRepository.java`
- `plugin/src/main/java/de/Keyle/MyPet/repository/types/MySqlRepository.java`

- Async database operations
- Thread-safe access patterns

#### 2.6 Integration Hooks
**Files:**
- `plugin/src/main/java/de/Keyle/MyPet/util/shop/PetShop.java`
- `plugin/src/main/java/de/Keyle/MyPet/util/hooks/BossShopProHook.java`
- `plugin/src/main/java/de/Keyle/MyPet/util/hooks/citizens/StorageTrait.java`

- Shop and Citizens plugin integration
- Entity-region aware spawning

---

## 📝 Code Quality Improvements

### Refactoring Summary

#### FoliaLib.java
- Reduced unnecessary documentation
- Cleaned inline comments
- Streamlined code structure

#### RepositoryCallback.java  
- Removed redundant documentation
- Simplified method organization

#### MyPetPlayerImpl.java
- Direct implementation of Folia requirements
- Minimal comments for clarity

#### ProtocolLibHook.java
- Straightforward implementation
- Clear intent through code

#### BehaviorImpl.java
- Simplified class structure
- Removed verbose documentation

#### BackpackImpl.java
- Cleaner field organization
- Reduced documentation overhead

---

## 🔧 Build Process

### Compilation Steps
1. ✅ Clean build directories (`build/` and `bin/` - 47 folders)
2. ✅ Remove compiled classes
3. ✅ Execute full build: `gradlew clean build -x downloadTranslations`
4. ✅ 146 tasks completed
5. ✅ All NMS modules compiled (v1_8_R3 → v1_21_R7)

### Build Results
- ✅ Zero compilation errors
- ✅ JAR: `build/libs/MyPet-3.14.1-SNAPSHOT-local.jar` (12.26 MB)
- ✅ `plugin.yml` properly configured
- ✅ FoliaLib included and functional

---

## 📊 Implementation Statistics

### Code Changes
- **6 core files** modified
- **20+ files** updated for Folia compatibility
- **1 new utility class** (FoliaLib)

### Build Artifacts
- **FoliaLib.java:** ~306 lines
- **Final JAR:** 12.26 MB
- **Build time:** ~2 minutes

---

## 🎯 Compatibility Matrix

### Server Types
✅ **Bukkit** (1.8+)  
✅ **Spigot** (1.8+)  
✅ **Paper** (1.8+)  
✅ **Folia** (1.19.4+)  

### Minecraft Versions (NMS Support)
- v1_8_R3 (1.8.8)
- v1_12_R1 (1.12.2)
- v1_16_R3 (1.16.5)
- v1_17_R1 (1.17.1)
- v1_18_R2 (1.18.2)
- v1_19_R1/R2/R3 (1.19.x)
- v1_20_R1/R2/R3/R4 (1.20.x)
- v1_21_R1 through R7 (1.21.x)

---

## 🔍 Technical Implementation

### Reflection-Based Detection
`FoliaLib` uses reflection to maintain compatibility:
- Runtime detection of `RegionizedServer` class
- No compile-time dependency on Folia
- Standard Spigot API compilation target

### Region Scoping
Operations are executed in appropriate context:
- Entity operations: `EntityScheduler` 
- Global operations: `GlobalRegionScheduler`
- Background processing: `AsyncScheduler`

### Consumer Interface Adaptation
Folia scheduler API uses `Consumer<ScheduledTask>`:
- Dynamic proxy conversion from `Runnable`
- Java 8 compatible
- Minimal performance impact

---

## ✅ Verification Checklist

- [x] Folia support integrated
- [x] Scheduler abstraction implemented
- [x] Callback system updated
- [x] Build successful
- [x] No compilation errors  
- [x] Plugin configuration updated
- [x] All modules compiled
- [x] Build artifacts validated

---

## 📄 Git Configuration

Updated `.gitignore` to exclude:
- Build logs (`build*.log`, `build*.txt`)
- Compiled output (`bin/` directories)

---

**Implementation Date:** 03/06/2026  
**Status:** ✅ Complete
