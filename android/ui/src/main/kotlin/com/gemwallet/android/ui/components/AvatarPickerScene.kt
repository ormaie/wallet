package com.gemwallet.android.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.image.AvatarPreset
import com.gemwallet.android.ui.components.image.AvatarPresetView
import com.gemwallet.android.ui.components.image.BoringAvatar
import com.gemwallet.android.ui.components.image.BoringAvatarPalette
import com.gemwallet.android.ui.components.image.BoringAvatarVariant
import com.gemwallet.android.ui.components.image.BoringAvatarView
import com.gemwallet.android.ui.components.image.StoredAvatarInfo
import com.gemwallet.android.ui.components.image.StoredAvatarSelection
import com.gemwallet.android.ui.components.image.WalletAvatar
import com.gemwallet.android.ui.components.image.inspectStoredAvatar
import com.gemwallet.android.ui.components.list_item.ListItemImage
import com.gemwallet.android.ui.components.screen.SceneTitle
import com.gemwallet.android.ui.icons.AppIcons
import com.gemwallet.android.ui.theme.WindowDimension
import com.gemwallet.android.ui.theme.alpha60
import com.gemwallet.android.ui.theme.hairlineThickness
import com.gemwallet.android.ui.theme.isCompactDimension
import com.gemwallet.android.ui.theme.neutralFill
import com.gemwallet.android.ui.theme.paddingLarge
import com.gemwallet.android.ui.theme.paddingMiddle
import com.gemwallet.android.ui.theme.paddingSmall
import com.gemwallet.android.ui.theme.plainContainer
import com.gemwallet.android.ui.theme.space10
import com.gemwallet.android.ui.theme.space2
import com.gemwallet.android.ui.theme.space8
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max

private const val PRESET_COLUMNS = 4
private const val GEOMETRIC_PRESET_COUNT = 12
private const val LANDSCAPE_SCROLL_THRESHOLD = 16
private const val LANDSCAPE_INITIAL_SCROLL_INDEX = 8
private const val TAB_PRESSED_SCALE = 0.95f
private const val ANIMATION_VISIBILITY_THRESHOLD = 0.001f
private const val TAB_ENTER_DURATION_MS = 220
private const val TAB_EXIT_DURATION_MS = 160
private const val TAB_SLIDE_DIVISOR = 6
private const val RESET_ICON_HIDDEN_SCALE = 0.85f

private val contentHorizontalPadding = 20.dp
private val previewVerticalPadding = 12.dp
private val previewAvatarSize = 52.dp
private val previewTextSpacing = 14.dp
private val tabRowBottomPadding = 4.dp
private val tabTouchTargetMinHeight = 48.dp
private val tabPillHorizontalPadding = 16.dp
private val tabPillVerticalPadding = 6.dp
private val uniqueGroupSpacing = 16.dp
private val uniqueAvatarOuterSize = 68.dp
private val uniqueAvatarCompactOuterSize = 60.dp
private val edgeFadeWidth = 24.dp
private val selectionRingWidth = 2.dp
private val selectionRingGap = 2.5.dp
private val presetSectionTopPadding = 4.dp

private val pressScaleAnimationSpec = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMedium,
    visibilityThreshold = ANIMATION_VISIBILITY_THRESHOLD,
)
private val colorAnimationSpec = spring<Color>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
)

private enum class AvatarPickerTab {
    Unique,
    Presets,
    Nft,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AvatarPickerScene(
    heroImage: ListItemImage,
    onClose: () -> Unit,
    onSelectPreset: (AvatarPreset) -> Unit,
    modifier: Modifier = Modifier,
    previewTitle: String? = null,
    previewSubtitle: String? = null,
    badgeImage: ListItemImage? = null,
    addressSeed: String? = null,
    storedAvatarInfo: StoredAvatarInfo? = null,
    snackbar: SnackbarHostState? = null,
    onRemove: (() -> Unit)? = null,
    onSelectBoring: ((BoringAvatar) -> Unit)? = null,
    nftContent: (@Composable (PaddingValues) -> Unit)? = null,
) {
    val hasUnique = !addressSeed.isNullOrBlank() && onSelectBoring != null
    val hasNft = nftContent != null
    val tabs = remember(hasUnique, hasNft) {
        buildList {
            if (hasUnique) add(AvatarPickerTab.Unique)
            add(AvatarPickerTab.Presets)
            if (hasNft) add(AvatarPickerTab.Nft)
        }
    }

    val initialSelection: StoredAvatarSelection? = when (heroImage) {
        is ListItemImage.Boring -> StoredAvatarSelection.Boring(
            variant = heroImage.avatar.variant,
            palette = heroImage.avatar.palette,
            paletteMode = heroImage.avatar.paletteMode,
        )

        is ListItemImage.Preset -> StoredAvatarSelection.Preset(heroImage.preset)
        is ListItemImage.Stored -> storedAvatarInfo?.selection
        else -> null
    }
    val initialTab = when {
        initialSelection is StoredAvatarSelection.Preset -> AvatarPickerTab.Presets
        hasUnique -> AvatarPickerTab.Unique
        else -> AvatarPickerTab.Presets
    }
    val initialBoring = initialSelection as? StoredAvatarSelection.Boring

    var selectedTab by rememberSaveable { mutableStateOf(initialTab) }
    val activeTab = if (selectedTab in tabs) selectedTab else tabs.first()

    var selectedBoringVariant by rememberSaveable { mutableStateOf(initialBoring?.variant) }
    var selectedBoringPalette by rememberSaveable { mutableStateOf(initialBoring?.palette) }
    var selectedPreset by rememberSaveable { mutableStateOf((initialSelection as? StoredAvatarSelection.Preset)?.preset) }
    var hydratedStoredSelection by rememberSaveable {
        mutableStateOf(heroImage !is ListItemImage.Stored || storedAvatarInfo != null)
    }

    val context = LocalContext.current
    LaunchedEffect(heroImage, storedAvatarInfo, addressSeed) {
        when (heroImage) {
            is ListItemImage.Stored -> {
                val info = storedAvatarInfo ?: withContext(Dispatchers.IO) {
                    inspectStoredAvatar(File(context.filesDir, heroImage.name))
                }
                when (val selection = info.selection) {
                    is StoredAvatarSelection.Boring -> {
                        selectedBoringVariant = selection.variant
                        selectedBoringPalette = selection.palette
                        selectedPreset = null
                        if (!hydratedStoredSelection && hasUnique) {
                            selectedTab = AvatarPickerTab.Unique
                            hydratedStoredSelection = true
                        }
                    }

                    is StoredAvatarSelection.Preset -> {
                        selectedPreset = selection.preset
                        selectedBoringVariant = null
                        selectedBoringPalette = null
                        if (!hydratedStoredSelection) {
                            selectedTab = AvatarPickerTab.Presets
                            hydratedStoredSelection = true
                        }
                    }

                    null -> {
                        selectedPreset = null
                        selectedBoringVariant = null
                        selectedBoringPalette = null
                        hydratedStoredSelection = true
                    }
                }
            }

            is ListItemImage.Boring -> {
                selectedBoringVariant = heroImage.avatar.variant
                selectedBoringPalette = heroImage.avatar.palette
                selectedPreset = null
                hydratedStoredSelection = true
            }

            is ListItemImage.Preset -> {
                selectedPreset = heroImage.preset
                selectedBoringVariant = null
                selectedBoringPalette = null
                hydratedStoredSelection = true
            }

            else -> {
                selectedBoringVariant = null
                selectedBoringPalette = null
                selectedPreset = null
                hydratedStoredSelection = true
            }
        }
    }

    val pageBackground = MaterialTheme.colorScheme.plainContainer
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = alpha60)
    val handleRemove = onRemove?.let { remove ->
        {
            selectedBoringVariant = null
            selectedBoringPalette = null
            selectedPreset = null
            hydratedStoredSelection = true
            remove()
        }
    }
    val bottomInsetsPadding = WindowInsets.systemBars
        .union(WindowInsets.displayCutout)
        .only(WindowInsetsSides.Bottom)
        .asPaddingValues()
        .calculateBottomPadding()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = pageBackground,
        contentColor = MaterialTheme.colorScheme.onSurface,
        topBar = {
            CenterAlignedTopAppBar(
                title = { SceneTitle(stringResource(R.string.common_avatar)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = AppIcons.ArrowBack,
                            contentDescription = stringResource(R.string.common_back),
                        )
                    }
                },
                actions = {
                    AnimatedVisibility(
                        visible = handleRemove != null,
                        enter = fadeIn(tween(TAB_ENTER_DURATION_MS)) + scaleIn(
                            initialScale = RESET_ICON_HIDDEN_SCALE,
                            animationSpec = tween(TAB_ENTER_DURATION_MS),
                        ),
                        exit = fadeOut(tween(TAB_EXIT_DURATION_MS)) + scaleOut(
                            targetScale = RESET_ICON_HIDDEN_SCALE,
                            animationSpec = tween(TAB_EXIT_DURATION_MS),
                        ),
                    ) {
                        IconButton(
                            onClick = { handleRemove?.invoke() },
                            modifier = Modifier.testTag("avatar_reset_action"),
                        ) {
                            Icon(
                                imageVector = AppIcons.Reset,
                                contentDescription = stringResource(R.string.common_delete),
                            )
                        }
                    }
                },
            )
        },
        snackbarHost = {
            if (snackbar != null) {
                SnackbarHost(snackbar)
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ConnectionStatusBannerHost()

            if (tabs.size > 1) {
                AvatarMicroPillTabs(
                    tabs = tabs,
                    selectedTab = activeTab,
                    onSelect = {
                        selectedTab = it
                        hydratedStoredSelection = true
                    },
                    modifier = Modifier.padding(bottom = tabRowBottomPadding),
                )
            }

            AvatarPreviewBar(
                heroImage = heroImage,
                badgeImage = badgeImage,
                title = previewTitle,
                subtitle = previewSubtitle,
                dividerColor = dividerColor,
            )

            AnimatedContent(
                targetState = activeTab,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    val slideIn = slideInHorizontally(animationSpec = tween(TAB_ENTER_DURATION_MS)) { width ->
                        if (forward) width / TAB_SLIDE_DIVISOR else -width / TAB_SLIDE_DIVISOR
                    }
                    val slideOut = slideOutHorizontally(animationSpec = tween(TAB_EXIT_DURATION_MS)) { width ->
                        if (forward) -width / TAB_SLIDE_DIVISOR else width / TAB_SLIDE_DIVISOR
                    }
                    (slideIn + fadeIn(tween(TAB_ENTER_DURATION_MS)))
                        .togetherWith(slideOut + fadeOut(tween(TAB_EXIT_DURATION_MS)))
                },
                label = "avatar_picker_tab_content",
            ) { tab ->
                when (tab) {
                    AvatarPickerTab.Unique -> if (hasUnique) {
                        val handleSelectBoring: (BoringAvatar) -> Unit = remember(onSelectBoring) {
                            { avatar ->
                                selectedBoringVariant = avatar.variant
                                selectedBoringPalette = avatar.palette
                                selectedPreset = null
                                hydratedStoredSelection = true
                                onSelectBoring(avatar)
                            }
                        }
                        UniqueBoringTabContent(
                            seed = addressSeed,
                            selectedVariant = selectedBoringVariant,
                            selectedPalette = selectedBoringPalette,
                            dividerColor = dividerColor,
                            bottomContentPadding = bottomInsetsPadding,
                            onSelectBoring = handleSelectBoring,
                        )
                    }

                    AvatarPickerTab.Presets -> {
                        val handleSelectPreset: (AvatarPreset) -> Unit = remember(onSelectPreset) {
                            { preset ->
                                selectedPreset = preset
                                selectedBoringVariant = null
                                selectedBoringPalette = null
                                hydratedStoredSelection = true
                                onSelectPreset(preset)
                            }
                        }
                        GeometricPresetsTabContent(
                            selectedPreset = selectedPreset,
                            dividerColor = dividerColor,
                            bottomContentPadding = bottomInsetsPadding,
                            onSelectPreset = handleSelectPreset,
                        )
                    }

                    AvatarPickerTab.Nft -> nftContent?.invoke(
                        PaddingValues(bottom = bottomInsetsPadding),
                    )
                }
            }
        }
    }
}

@Composable
private fun AvatarMicroPillTabs(
    tabs: List<AvatarPickerTab>,
    selectedTab: AvatarPickerTab,
    onSelect: (AvatarPickerTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEach { tab ->
            MicroPillTabButton(
                tab = tab,
                selected = tab == selectedTab,
                onSelect = { onSelect(tab) },
            )
        }
    }
}

@Composable
private fun MicroPillTabButton(
    tab: AvatarPickerTab,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScaleState = animateFloatAsState(
        targetValue = if (isPressed) TAB_PRESSED_SCALE else 1f,
        animationSpec = pressScaleAnimationSpec,
        visibilityThreshold = ANIMATION_VISIBILITY_THRESHOLD,
        label = "avatar_tab_press",
    )
    val containerColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.neutralFill else Color.Transparent,
        animationSpec = colorAnimationSpec,
        label = "avatar_tab_container",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.secondary,
        animationSpec = colorAnimationSpec,
        label = "avatar_tab_text",
    )

    Box(
        modifier = Modifier
            .testTag(tab.testTag())
            .defaultMinSize(minHeight = tabTouchTargetMinHeight)
            .clip(CircleShape)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onSelect,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(containerColor, CircleShape)
                .padding(
                    horizontal = tabPillHorizontalPadding,
                    vertical = tabPillVerticalPadding,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(tab.labelRes()),
                modifier = Modifier.graphicsLayer {
                    val scale = pressScaleState.value
                    scaleX = scale
                    scaleY = scale
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = textColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun AvatarPreviewBar(
    heroImage: ListItemImage,
    badgeImage: ListItemImage?,
    title: String?,
    subtitle: String?,
    dividerColor: Color,
) {
    val resolvedTitle = title?.takeIf { it.isNotBlank() }
    val resolvedSubtitle = subtitle?.takeIf { it.isNotBlank() }

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = hairlineThickness, color = dividerColor)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = contentHorizontalPadding,
                    vertical = previewVerticalPadding,
                ),
            horizontalArrangement = if (resolvedTitle != null) {
                Arrangement.spacedBy(previewTextSpacing)
            } else {
                Arrangement.Center
            },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WalletAvatar(
                image = heroImage,
                size = previewAvatarSize,
                badgeImage = badgeImage,
            )
            if (resolvedTitle != null) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(space2),
                ) {
                    Text(
                        text = resolvedTitle,
                        modifier = Modifier.testTag("avatar_preview_title"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (resolvedSubtitle != null) {
                        Text(
                            text = resolvedSubtitle,
                            modifier = Modifier.testTag("avatar_preview_subtitle"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
        HorizontalDivider(thickness = hairlineThickness, color = dividerColor)
    }
}

@Composable
private fun AvatarSectionHeader(
    title: String,
    isActive: Boolean,
    dividerColor: Color,
    modifier: Modifier = Modifier,
) {
    val labelColor by animateColorAsState(
        targetValue = if (isActive) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.secondary,
        animationSpec = colorAnimationSpec,
        label = "avatar_section_label_color",
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(space10),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = labelColor,
            maxLines = 1,
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = hairlineThickness,
            color = dividerColor,
        )
    }
}

@Composable
private fun UniqueBoringTabContent(
    seed: String,
    selectedVariant: BoringAvatarVariant?,
    selectedPalette: BoringAvatarPalette?,
    dividerColor: Color,
    bottomContentPadding: Dp,
    onSelectBoring: (BoringAvatar) -> Unit,
) {
    val isCompactWidth = isCompactDimension(WindowDimension.Width)
    val itemSize = if (isCompactWidth) uniqueAvatarCompactOuterSize else uniqueAvatarOuterSize
    val variants = BoringAvatarVariant.entries

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = paddingMiddle,
            bottom = paddingLarge + bottomContentPadding,
        ),
        verticalArrangement = Arrangement.spacedBy(uniqueGroupSpacing),
    ) {
        items(variants, key = { it.name }) { variant ->
            UniqueStyleRow(
                seed = seed,
                variant = variant,
                selectedPalette = if (selectedVariant == variant) selectedPalette else null,
                itemSize = itemSize,
                dividerColor = dividerColor,
                onSelectBoring = onSelectBoring,
            )
        }
    }
}

@Composable
private fun UniqueStyleRow(
    seed: String,
    variant: BoringAvatarVariant,
    selectedPalette: BoringAvatarPalette?,
    itemSize: Dp,
    dividerColor: Color,
    onSelectBoring: (BoringAvatar) -> Unit,
) {
    val palettes = BoringAvatarPalette.entries
    val avatars = remember(seed, variant) {
        palettes.map { palette ->
            BoringAvatar(
                seed = seed,
                variant = variant,
                palette = palette,
            )
        }
    }
    val initialIndex = remember(variant, selectedPalette) {
        selectedPalette?.let(palettes::indexOf)?.takeIf { it >= 0 } ?: 0
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val edgeFadePx = with(LocalDensity.current) { edgeFadeWidth.toPx() }

    LaunchedEffect(selectedPalette, edgeFadePx) {
        val index = selectedPalette?.let(palettes::indexOf) ?: return@LaunchedEffect
        if (index < 0) return@LaunchedEffect
        val layoutInfo = listState.layoutInfo
        val itemInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
        if (itemInfo == null) {
            listState.animateScrollToItem(index)
            return@LaunchedEffect
        }
        val viewportWidth = layoutInfo.viewportSize.width.toFloat()
        if (viewportWidth <= 0f) return@LaunchedEffect
        val startPadding = layoutInfo.beforeContentPadding.toFloat()
        val endPadding = layoutInfo.afterContentPadding.toFloat()
        val visualStart = itemInfo.offset.toFloat() + startPadding
        val visualEnd = visualStart + itemInfo.size.toFloat()
        val clearStart = if (index == 0) startPadding else max(startPadding, edgeFadePx)
        val clearEnd = if (index == palettes.lastIndex) {
            viewportWidth - endPadding
        } else {
            viewportWidth - max(endPadding, edgeFadePx)
        }
        val delta = when {
            visualEnd > clearEnd -> visualEnd - clearEnd
            visualStart < clearStart -> visualStart - clearStart
            else -> 0f
        }
        if (delta != 0f) {
            listState.animateScrollBy(delta)
        }
    }

    val canScrollBackward by remember(listState) { derivedStateOf { listState.canScrollBackward } }
    val canScrollForward by remember(listState) { derivedStateOf { listState.canScrollForward } }
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val fadeLeft = if (isRtl) canScrollForward else canScrollBackward
    val fadeRight = if (isRtl) canScrollBackward else canScrollForward

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(paddingSmall),
    ) {
        AvatarSectionHeader(
            title = stringResource(variant.labelRes()),
            isActive = selectedPalette != null,
            dividerColor = dividerColor,
            modifier = Modifier.padding(horizontal = contentHorizontalPadding),
        )
        LazyRow(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("avatar_boring_row_${variant.name}")
                .horizontalEdgeFade(
                    fadeLeft = fadeLeft,
                    fadeRight = fadeRight,
                    edgeWidth = edgeFadeWidth,
                ),
            contentPadding = PaddingValues(horizontal = contentHorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(space10),
        ) {
            items(avatars, key = { it.palette.name }) { avatar ->
                BoringAvatarTile(
                    avatar = avatar,
                    size = itemSize,
                    selected = selectedPalette == avatar.palette,
                    onSelect = onSelectBoring,
                )
            }
        }
    }
}

@Composable
private fun BoringAvatarTile(
    avatar: BoringAvatar,
    size: Dp,
    selected: Boolean,
    onSelect: (BoringAvatar) -> Unit,
) {
    val ringColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
        animationSpec = colorAnimationSpec,
        label = "avatar_boring_ring_color",
    )
    val handleClick = remember(avatar, onSelect) { { onSelect(avatar) } }

    Box(
        modifier = Modifier
            .size(size)
            .border(width = selectionRingWidth, color = ringColor, shape = CircleShape)
            .padding(selectionRingGap),
    ) {
        BoringAvatarView(
            avatar = avatar,
            modifier = Modifier
                .fillMaxSize()
                .testTag("avatar_boring_${avatar.variant.name}_${avatar.palette.name}"),
            onClick = handleClick,
        )
    }
}

@Composable
private fun GeometricPresetsTabContent(
    selectedPreset: AvatarPreset?,
    dividerColor: Color,
    bottomContentPadding: Dp,
    onSelectPreset: (AvatarPreset) -> Unit,
) {
    val geometricPresets = remember { AvatarPreset.entries.take(GEOMETRIC_PRESET_COUNT) }
    val landscapePresets = remember { AvatarPreset.entries.drop(GEOMETRIC_PRESET_COUNT) }
    val isGeometricActive = selectedPreset != null && selectedPreset.ordinal < GEOMETRIC_PRESET_COUNT
    val isLandscapeActive = selectedPreset != null && selectedPreset.ordinal >= GEOMETRIC_PRESET_COUNT
    val initialScrollIndex = if (selectedPreset != null && selectedPreset.ordinal >= LANDSCAPE_SCROLL_THRESHOLD) {
        LANDSCAPE_INITIAL_SCROLL_INDEX
    } else {
        0
    }
    val gridState = rememberLazyGridState(initialFirstVisibleItemIndex = initialScrollIndex)

    LazyVerticalGrid(
        columns = GridCells.Fixed(PRESET_COLUMNS),
        state = gridState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = contentHorizontalPadding,
            end = contentHorizontalPadding,
            top = paddingMiddle,
            bottom = paddingLarge + bottomContentPadding,
        ),
        horizontalArrangement = Arrangement.spacedBy(space10),
        verticalArrangement = Arrangement.spacedBy(space10),
    ) {
        item(key = "preset_group_geometric", span = { GridItemSpan(PRESET_COLUMNS) }) {
            AvatarSectionHeader(
                title = stringResource(R.string.avatar_presets_geometric),
                isActive = isGeometricActive,
                dividerColor = dividerColor,
            )
        }
        items(geometricPresets, key = { it.name }) { preset ->
            PresetGridItem(
                preset = preset,
                selected = preset == selectedPreset,
                onSelect = onSelectPreset,
            )
        }
        if (landscapePresets.isNotEmpty()) {
            item(key = "preset_group_landscape", span = { GridItemSpan(PRESET_COLUMNS) }) {
                AvatarSectionHeader(
                    title = stringResource(R.string.avatar_presets_landscape),
                    isActive = isLandscapeActive,
                    dividerColor = dividerColor,
                    modifier = Modifier.padding(top = presetSectionTopPadding),
                )
            }
            items(landscapePresets, key = { it.name }) { preset ->
                PresetGridItem(
                    preset = preset,
                    selected = preset == selectedPreset,
                    onSelect = onSelectPreset,
                )
            }
        }
    }
}

@Composable
private fun PresetGridItem(
    preset: AvatarPreset,
    selected: Boolean,
    onSelect: (AvatarPreset) -> Unit,
) {
    val ringColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
        animationSpec = colorAnimationSpec,
        label = "avatar_preset_ring_color",
    )
    val handleClick = remember(preset, onSelect) { { onSelect(preset) } }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .border(width = selectionRingWidth, color = ringColor, shape = CircleShape)
            .padding(selectionRingGap),
    ) {
        AvatarPresetView(
            preset = preset,
            modifier = Modifier
                .fillMaxSize()
                .testTag("avatar_preset_${preset.name}"),
            onClick = handleClick,
        )
    }
}

private fun Modifier.horizontalEdgeFade(
    fadeLeft: Boolean,
    fadeRight: Boolean,
    edgeWidth: Dp,
): Modifier {
    if (!fadeLeft && !fadeRight) return this
    return graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        .drawWithContent {
            drawContent()
            val fadePx = edgeWidth.toPx().coerceAtMost(size.width / 2f)
            if (fadePx <= 0f) return@drawWithContent
            if (fadeLeft) {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color.Black),
                        startX = 0f,
                        endX = fadePx,
                    ),
                    size = Size(fadePx, size.height),
                    blendMode = BlendMode.DstIn,
                )
            }
            if (fadeRight) {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Black, Color.Transparent),
                        startX = size.width - fadePx,
                        endX = size.width,
                    ),
                    topLeft = Offset(size.width - fadePx, 0f),
                    size = Size(fadePx, size.height),
                    blendMode = BlendMode.DstIn,
                )
            }
        }
}

@StringRes
private fun AvatarPickerTab.labelRes(): Int = when (this) {
    AvatarPickerTab.Unique -> R.string.avatar_unique
    AvatarPickerTab.Presets -> R.string.avatar_presets
    AvatarPickerTab.Nft -> R.string.avatar_nft
}

private fun AvatarPickerTab.testTag(): String = when (this) {
    AvatarPickerTab.Unique -> "avatar_tab_unique"
    AvatarPickerTab.Presets -> "avatar_tab_presets"
    AvatarPickerTab.Nft -> "avatar_tab_nft"
}

@StringRes
private fun BoringAvatarVariant.labelRes(): Int = when (this) {
    BoringAvatarVariant.Bauhaus -> R.string.avatar_style_bauhaus
    BoringAvatarVariant.Ring -> R.string.avatar_style_ring
    BoringAvatarVariant.Beam -> R.string.avatar_style_beam
    BoringAvatarVariant.Sunset -> R.string.avatar_style_sunset
    BoringAvatarVariant.Marble -> R.string.avatar_style_marble
}
