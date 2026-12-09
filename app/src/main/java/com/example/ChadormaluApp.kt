package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.data.IndGalleryRepository

class ChadormaluApp : Application(), ImageLoaderFactory {
  override fun onCreate() {
    super.onCreate()
    IndGalleryRepository.ensureLoadedFromCache(this)
  }

  override fun newImageLoader(): ImageLoader =
    ImageLoader.Builder(this)
      .memoryCache {
        MemoryCache.Builder(this)
          .maxSizePercent(0.20)
          .build()
      }
      .diskCache {
        DiskCache.Builder()
          .directory(cacheDir.resolve("image_cache"))
          .maxSizeBytes(32L * 1024L * 1024L)
          .build()
      }
      .allowHardware(true)
      .crossfade(120)
      .build()
}
