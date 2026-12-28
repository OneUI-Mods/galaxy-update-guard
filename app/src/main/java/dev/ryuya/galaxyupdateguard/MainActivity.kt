package dev.ryuya.galaxyupdateguard

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import android.widget.AdapterView
import android.widget.AdapterView.OnItemClickListener
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.LinearLayout.LayoutParams
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.OnApplyWindowInsetsListener
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsCompat.Type
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.button.MaterialButton
import com.google.android.material.color.DynamicColors
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.textview.MaterialTextView

class MainActivity : AppCompatActivity() {
    private lateinit var model: GuardModel
    private var pages: SettingsTabs? = null
    private var title: MaterialTextView? = null
    private var heroIcon: ImageView? = null
    private var detail: MaterialTextView? = null
    private var error: MaterialTextView? = null
    private var toggle: MaterialSwitch? = null
    private var restore: MaterialButton? = null
    private var refresh: MaterialButton? = null
    private var progress: LinearProgressIndicator? = null
    private val serviceRows = linkedMapOf<String, MaterialTextView>()
    private var binding: Boolean = false

    public override fun onCreate(saved: Bundle?) {
        if (isMaterialYouEnabled(this)) DynamicColors.applyToActivityIfAvailable(this)
        super.onCreate(saved)
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false)
        val root = Ui.column(this, 0)
        setContentView(root)
        ViewCompat.setOnApplyWindowInsetsListener(
            root,
            OnApplyWindowInsetsListener { view: View?, insets: WindowInsetsCompat? ->
                val bars = insets!!.getInsets(Type.systemBars() or Type.displayCutout())
                view!!.setPadding(bars.left, bars.top, bars.right, bars.bottom)
                insets
            },
        )
        ViewCompat.requestApplyInsets(root)
        val heading = Ui.column(this, 20)
        val appTitle =
            Ui.text(
                heading,
                getString(R.string.app_name),
                com.google.android.material.R.style.TextAppearance_Material3_HeadlineSmall,
            )
        ViewCompat.setAccessibilityHeading(appTitle, true)
        root.addView(heading)
        pages = SettingsTabs(this, root, saved)
        addControlPage(pages!!.page(R.string.tab_control))
        addInfoPage(pages!!.page(R.string.tab_info))
        pages!!.restore()
        model = ViewModelProvider(this).get<GuardModel>(GuardModel::class.java)
        model.state().observe(this, ::bind)
        toggle!!.setOnCheckedChangeListener { _, checked ->
            if (!binding) model.change(checked)
        }
    }

    override fun onResume() {
        super.onResume()
        // 初回の読込もここに集約し、操作中は完了時の検証結果を待つ。
        if (model.state().value?.busy != true) model.refresh(clearError = false)
    }

    override fun onSaveInstanceState(out: Bundle) {
        super.onSaveInstanceState(out)
        pages!!.save(out)
    }

    private fun addControlPage(body: LinearLayout) {
        val hero = Ui.card(body, com.google.android.material.R.attr.colorPrimaryContainer)
        val icon = ImageView(this)
        icon.setImageResource(R.drawable.ic_guard_status)
        heroIcon = icon
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO)
        hero.addView(icon, LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)))
        Ui.text(
            hero,
            getString(R.string.device_scope),
            com.google.android.material.R.style.TextAppearance_Material3_LabelLarge,
        )
        title =
            Ui.text(
                hero,
                getString(R.string.state_loading),
                com.google.android.material.R.style.TextAppearance_Material3_HeadlineSmall,
            )
        title!!.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE)
        detail =
            Ui.text(
                hero,
                "",
                com.google.android.material.R.style.TextAppearance_Material3_BodyMedium,
            )
        progress = LinearProgressIndicator(this)
        progress!!.setIndeterminate(true)
        progress!!.setVisibility(View.GONE)
        hero.addView(progress, LayoutParams(-1, -2))
        val control = Ui.card(body, com.google.android.material.R.attr.colorSurfaceContainerLow)
        toggle = MaterialSwitch(this).apply {
            id = R.id.guard_switch
            // 旧版の保存状態からもチェック変更の通知を発生させない。
            isSaveEnabled = false
            isSaveFromParentEnabled = false
        }
        toggle!!.setText(R.string.block_title)
        toggle!!.setTextAppearance(
            com.google.android.material.R.style.TextAppearance_Material3_TitleMedium
        )
        toggle!!.setMinHeight(Ui.dp(this, 64))
        toggle!!.setEnabled(false)
        control.addView(toggle, LayoutParams(-1, -2))
        Ui.text(
            control,
            getString(R.string.root_note),
            com.google.android.material.R.style.TextAppearance_Material3_BodyMedium,
        )
        restore = button(control, R.string.restore, Runnable { model.change(false) })
        restore!!.setVisibility(View.GONE)
        error =
            Ui.text(
                control,
                "",
                com.google.android.material.R.style.TextAppearance_Material3_BodyMedium,
            )
        error!!.setTextColor(Ui.color(error, androidx.appcompat.R.attr.colorError))
        error!!.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE)
        error!!.setVisibility(View.GONE)
        val services = Ui.card(body, com.google.android.material.R.attr.colorSurfaceContainerLow)
        Ui.text(
            services,
            getString(R.string.services_title),
            com.google.android.material.R.style.TextAppearance_Material3_TitleMedium,
        )
        for (name in UpdatePackages.ALL) {
            val row =
                Ui.text(
                    services,
                    name,
                    com.google.android.material.R.style.TextAppearance_Material3_BodyMedium,
                )
            row.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8))
            serviceRows.put(name, row)
        }
        refresh =
            button(services, R.string.refresh, Runnable { model.refresh(clearError = true) })
        val scope = Ui.card(body, com.google.android.material.R.attr.colorSurfaceContainerLow)
        Ui.text(
            scope,
            getString(R.string.scope_title),
            com.google.android.material.R.style.TextAppearance_Material3_TitleMedium,
        )
        Ui.text(
            scope,
            getString(R.string.scope_body),
            com.google.android.material.R.style.TextAppearance_Material3_BodyMedium,
        )
        Ui.text(
            scope,
            getString(R.string.status_external_note),
            com.google.android.material.R.style.TextAppearance_Material3_BodySmall,
        )
    }

    private fun addInfoPage(body: LinearLayout) {
        val appearance =
            Ui.card(body, com.google.android.material.R.attr.colorSurfaceContainerLow)
        Ui.text(
            appearance,
            getString(R.string.appearance),
            com.google.android.material.R.style.TextAppearance_Material3_TitleMedium,
        )
        val field = TextInputLayout(this)
        field.setHint(R.string.language)
        field.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE)
        field.setEndIconMode(TextInputLayout.END_ICON_DROPDOWN_MENU)
        val choice = MaterialAutoCompleteTextView(field.getContext())
        choice.setInputType(0)
        val labels =
            arrayOf(
                getString(R.string.system_default),
                "日本語",
                "English",
                "한국어",
                "简体中文",
                "繁體中文",
                "Русский",
                "Português (Brasil)",
                "Bahasa Indonesia",
                "Türkçe",
                "Español",
            )
        val tags = arrayOf("", "ja", "en", "ko", "zh-CN", "zh-TW", "ru", "pt-BR", "id", "tr", "es")
        choice.setSimpleItems(labels)
        // 地域・文字体系（zh-CN/zh-TW）および旧言語コード（in/id）を含めて対応タグへ正規化する。
        val locale = AppCompatDelegate.getApplicationLocales()[0]
        val normalizedTag =
            when (val lang = locale?.language?.lowercase()) {
                null, "" -> ""
                "zh" ->
                    if (
                        locale.script.equals("Hant", ignoreCase = true) ||
                            locale.country.uppercase() in setOf("TW", "HK", "MO")
                    ) {
                        "zh-TW"
                    } else {
                        "zh-CN"
                    }
                "pt" -> "pt-BR"
                "id", "in" -> "id"
                else -> lang
            }
        val selected = tags.indexOfFirst { it.equals(normalizedTag, ignoreCase = true) }.coerceAtLeast(0)
        choice.setText(labels[selected], false)
        choice.setOnItemClickListener(
            OnItemClickListener { parent: AdapterView<*>?, view: View?, position: Int, id: Long ->
                AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(tags[position])
                )
            }
        )
        field.addView(choice)
        appearance.addView(field, LayoutParams(-1, -2))
        addMaterialYouCard(body)
        val about = Ui.card(body, com.google.android.material.R.attr.colorSurfaceContainerLow)
        Ui.text(
            about,
            getString(R.string.about_title),
            com.google.android.material.R.style.TextAppearance_Material3_TitleMedium,
        )
        Ui.text(
            about,
            getString(R.string.version, BuildConfig.VERSION_NAME),
            com.google.android.material.R.style.TextAppearance_Material3_BodyMedium,
        )
        Ui.text(
            about,
            getString(R.string.about_body),
            com.google.android.material.R.style.TextAppearance_Material3_BodyMedium,
        )
        button(
            about,
            R.string.legal_title,
            Runnable { startActivity(Intent(this, LicensesActivity::class.java)) },
        )
        val privacy = Ui.card(body, com.google.android.material.R.attr.colorSurfaceContainerLow)
        Ui.text(
            privacy,
            getString(R.string.privacy_title),
            com.google.android.material.R.style.TextAppearance_Material3_TitleMedium,
        )
        Ui.text(
            privacy,
            getString(R.string.privacy_body),
            com.google.android.material.R.style.TextAppearance_Material3_BodyMedium,
        )
        val removal = Ui.card(body, com.google.android.material.R.attr.colorSurfaceContainerLow)
        Ui.text(
            removal,
            getString(R.string.important_title),
            com.google.android.material.R.style.TextAppearance_Material3_TitleMedium,
        )
        Ui.text(
            removal,
            getString(R.string.important_body),
            com.google.android.material.R.style.TextAppearance_Material3_BodyMedium,
        )
    }

    private fun button(parent: LinearLayout, label: Int, action: Runnable): MaterialButton {
        val button =
            MaterialButton(
                this,
                null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle,
            )
        button.setText(label)
        button.setMinHeight(Ui.dp(this, 48))
        button.setOnClickListener(OnClickListener { view: View? -> action.run() })
        val params = LayoutParams(-1, -2)
        params.topMargin = Ui.dp(this, 12)
        parent.addView(button, params)
        return button
    }

    private fun bind(state: GuardModel.State) {
        val requested = state.journal?.requested == true
        val heading: Int
        val description: Int
        when {
            state.status == GuardModel.Status.Loading -> {
                heading = R.string.state_loading
                description = 0
            }
            state.status == GuardModel.Status.ReadFailed -> {
                heading = R.string.state_failed
                description = R.string.read_failed_detail
            }
            state.status == GuardModel.Status.Unsupported -> {
                heading = R.string.state_unsupported
                description = if (PackageBackend.supportedDevice()) R.string.no_services
                    else R.string.unsupported_detail
            }
            state.journal != null && (!requested || !state.canBlock) -> {
                heading = R.string.state_recovery
                description = R.string.recovery_detail
            }
            requested && state.targets.values.all { it.state.raw == 3 } -> {
                heading = R.string.state_blocked
                description = R.string.blocked_detail
            }
            !requested && state.targets.values.all { it.state.status == UpdatePackages.Status.Disabled } -> {
                heading = R.string.state_external
                description = R.string.blocked_detail
            }
            requested || state.targets.values.any { it.state.status != UpdatePackages.Status.Enabled } -> {
                heading = R.string.state_partial
                description = R.string.partial_detail
            }
            else -> {
                heading = R.string.state_open
                description = R.string.open_detail
            }
        }
        heroIcon?.setImageResource(
            if (heading == R.string.state_unsupported) R.drawable.ic_unsupported
            else R.drawable.ic_guard_status
        )
        title!!.setText(if (state.busy) R.string.working else heading)
        detail!!.text = if (description == 0) "" else getString(description)
        binding = true
        toggle!!.isChecked = requested
        toggle!!.isEnabled = !state.busy && state.canBlock
        binding = false
        restore!!.visibility = if (state.canRestore) View.VISIBLE else View.GONE
        restore!!.isEnabled = !state.busy
        refresh!!.isEnabled = !state.busy
        progress!!.visibility = if (state.busy || state.status == GuardModel.Status.Loading) {
            View.VISIBLE
        } else View.GONE
        val showError = state.error != 0 && state.error != heading
        error!!.visibility = if (showError) View.VISIBLE else View.GONE
        if (showError) error!!.setText(state.error)
        serviceRows.forEach { (name, row) ->
            val target = state.targets[name]
            row.text = if (target == null) {
                val missing = when (state.status) {
                    GuardModel.Status.Loading -> R.string.state_loading
                    GuardModel.Status.ReadFailed -> R.string.state_failed
                    else -> if (PackageBackend.supportedDevice()) R.string.service_missing
                        else R.string.state_unsupported
                }
                "$name\n${getString(missing)}"
            } else {
                val version = target.version?.let { "  ·  $it" }.orEmpty()
                "${target.label}  ·  ${getString(target.state.statusLabel())}\n$name$version"
            }
        }
    }
}

@StringRes
internal fun UpdatePackages.State.statusLabel(): Int =
    when (status) {
        UpdatePackages.Status.Enabled ->
            if (raw == 0) R.string.service_default_enabled else R.string.service_enabled
        UpdatePackages.Status.Disabled ->
            if (raw == 0) R.string.service_default_disabled else R.string.service_disabled
        UpdatePackages.Status.DisabledUntilUsed -> R.string.service_disabled_until_used
    }
