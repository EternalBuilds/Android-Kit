package io.github.eternalbuilds.kit.ui

import android.content.Intent
import androidx.annotation.RawRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import com.mikepenz.aboutlibraries.ui.compose.m3.LibrariesContainer
import io.github.eternalbuilds.kit.R

// ---------------------------------------------------------------------------------------------
// The About group every EternalBuilds app ends its settings with: the app's version, a link to
// its source code, and the licenses of the libraries it uses.
// ---------------------------------------------------------------------------------------------

/** The About header and card. [sourceUrl] is the app's repo; licenses open on their own page. */
@Composable
fun AboutSection(appName: String, sourceUrl: String, onOpenLicenses: () -> Unit) {
  val context = LocalContext.current
  val version =
      remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
      }
  SectionHeader(stringResource(R.string.kit_about_section))
  SectionCard {
    ListItem(
        colors = transparentListItem(),
        leadingContent = { Icon(Icons.Outlined.Info, null) },
        headlineContent = { Text(appName) },
        supportingContent = { Text(stringResource(R.string.kit_version, version)) },
    )
    RowDivider()
    ListItem(
        modifier = Modifier.clickable { context.startActivity(Intent(Intent.ACTION_VIEW, sourceUrl.toUri())) },
        colors = transparentListItem(),
        leadingContent = { Icon(Icons.Outlined.Code, null) },
        headlineContent = { Text(stringResource(R.string.kit_source_code)) },
        supportingContent = { Text(stringResource(R.string.kit_source_summary)) },
    )
    RowDivider()
    ListItem(
        modifier = Modifier.clickable(onClick = onOpenLicenses),
        colors = transparentListItem(),
        leadingContent = { Icon(Icons.Outlined.Gavel, null) },
        headlineContent = { Text(stringResource(R.string.kit_licenses)) },
        supportingContent = { Text(stringResource(R.string.kit_licenses_summary)) },
        trailingContent = { Chevron() },
    )
  }
}

/**
 * The licenses page. [libraries] is the `R.raw.aboutlibraries` file the AboutLibraries Gradle
 * plugin generates for the app.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicensesPage(@RawRes libraries: Int, onBack: () -> Unit) {
  Scaffold(
      topBar = {
        TopAppBar(
            title = { Text(stringResource(R.string.kit_licenses)) },
            navigationIcon = {
              IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.kit_back))
              }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = pageBackground()),
        )
      },
      containerColor = pageBackground(),
  ) { padding ->
    val list = produceLibraries(libraries).value
    LibrariesContainer(libraries = list, modifier = Modifier.padding(padding).fillMaxSize())
  }
}
