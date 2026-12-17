package com.example

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.ComicEntity
import com.example.data.LibraryRepository
import com.example.data.SettingsRepository
import com.example.reader.engine.ArchiveCacheManager
import com.example.ui.library.LibraryScreen
import com.example.ui.library.LibraryViewModel
import com.example.ui.reader.ReaderScreen
import com.example.ui.reader.ReaderViewModel
import com.example.ui.theme.TwoMangaTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var libraryRepository: LibraryRepository
    private lateinit var settingsRepository: SettingsRepository

    private var externalOpenUri by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val db = AppDatabase.getInstance(applicationContext)
        val cacheManager = ArchiveCacheManager(applicationContext)
        libraryRepository = LibraryRepository(applicationContext, db.libraryDao(), cacheManager)
        settingsRepository = SettingsRepository(applicationContext)

        if (intent?.action == Intent.ACTION_VIEW) {
            externalOpenUri = intent.data
        }

        setContent {
            TwoMangaTheme(rtl = true) {
                val libraryViewModel: LibraryViewModel = viewModel(
                    factory = LibraryViewModel.Factory(libraryRepository, settingsRepository)
                )
                val readerViewModel: ReaderViewModel = viewModel(
                    factory = ReaderViewModel.Factory(libraryRepository, settingsRepository)
                )

                var activeReadingSession by remember {
                    mutableStateOf<Pair<ComicEntity, List<ComicEntity>>?>(null)
                }

                // Handle ACTION_VIEW intents from external file managers (ZIP, CBZ, CBR, PDF)
                val pendingUri = externalOpenUri
                LaunchedEffect(pendingUri) {
                    if (pendingUri != null) {
                        lifecycleScope.launch {
                            val comic = libraryRepository.importSingleFile(pendingUri)
                            externalOpenUri = null
                            if (comic != null) {
                                val chapters = libraryViewModel.chaptersFor(comic)
                                activeReadingSession = comic to chapters
                                readerViewModel.openComic(comic, chapters)
                            }
                        }
                    }
                }

                val session = activeReadingSession
                if (session == null) {
                    LibraryScreen(
                        viewModel = libraryViewModel,
                        onOpenComic = { comic, chapters ->
                            activeReadingSession = comic to chapters
                            readerViewModel.openComic(comic, chapters)
                        }
                    )
                } else {
                    ReaderScreen(
                        viewModel = readerViewModel,
                        onExitToLibrary = {
                            activeReadingSession = null
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == Intent.ACTION_VIEW) {
            externalOpenUri = intent.data
        }
    }
}
