package com.yohai.mycoffee.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.yohai.mycoffee.AppVersion
import com.yohai.mycoffee.rememberAppVersion
import mycoffee.composeapp.generated.resources.Res
import mycoffee.composeapp.generated.resources.about
import mycoffee.composeapp.generated.resources.apache_license_2_0
import mycoffee.composeapp.generated.resources.contact_support
import mycoffee.composeapp.generated.resources.license_androidx
import mycoffee.composeapp.generated.resources.license_compose_multiplatform
import mycoffee.composeapp.generated.resources.license_kotlin
import mycoffee.composeapp.generated.resources.open_source_licenses
import mycoffee.composeapp.generated.resources.privacy
import mycoffee.composeapp.generated.resources.privacy_policy
import mycoffee.composeapp.generated.resources.version_name
import mycoffee.composeapp.generated.resources.version_name_with_code
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

// Hosted from docs/privacy-policy.md by GitHub Pages.
private const val PRIVACY_POLICY_URL = "https://yohai109.github.io/MyCoffee/privacy-policy.html"
private const val SUPPORT_URL = "mailto:yohai109@gmail.com?subject=MyCoffee%20support"

private data class LicenseLink(
    val name: StringResource,
    val url: String,
)

private val LicenseLinks = listOf(
    LicenseLink(
        Res.string.license_compose_multiplatform,
        "https://github.com/JetBrains/compose-multiplatform/blob/master/LICENSE.txt",
    ),
    LicenseLink(Res.string.license_androidx, "https://www.apache.org/licenses/LICENSE-2.0"),
    LicenseLink(
        Res.string.license_kotlin,
        "https://github.com/JetBrains/kotlin/blob/master/license/LICENSE.txt",
    ),
)

@Composable
fun AboutSection(version: AppVersion = rememberAppVersion()) {
    val uriHandler = LocalUriHandler.current
    val code = version.code

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(stringResource(Res.string.about), style = MaterialTheme.typography.titleMedium)
        Text(
            text = if (code != null) {
                stringResource(Res.string.version_name_with_code, version.name, code)
            } else {
                stringResource(Res.string.version_name, version.name)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
        )

        Text(stringResource(Res.string.open_source_licenses), style = MaterialTheme.typography.titleSmall)
        LicenseLinks.forEach { license ->
            TextButton(
                onClick = { uriHandler.openUri(license.url) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    "${stringResource(license.name)} (${stringResource(Res.string.apache_license_2_0)})",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Text(stringResource(Res.string.privacy), style = MaterialTheme.typography.titleSmall)
        TextButton(
            onClick = { uriHandler.openUri(PRIVACY_POLICY_URL) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(Res.string.privacy_policy), modifier = Modifier.fillMaxWidth())
        }
        TextButton(
            onClick = { uriHandler.openUri(SUPPORT_URL) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(Res.string.contact_support), modifier = Modifier.fillMaxWidth())
        }
    }
}
