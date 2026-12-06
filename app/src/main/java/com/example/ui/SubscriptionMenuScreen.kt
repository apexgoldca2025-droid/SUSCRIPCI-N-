package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.model.BillingCycle
import com.example.model.PlanCatalog
import com.example.model.PlanTier
import com.example.model.SubscriptionPlan
import com.example.ui.theme.BluePlanBorder
import com.example.ui.theme.BluePlanButton
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.DarkTextSecondary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldTintDark
import com.example.ui.theme.FooterYellow
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassInputFill
import com.example.ui.theme.GlassPillSelected
import com.example.ui.theme.GlassPillTrack
import com.example.ui.theme.GoldPlanBorder
import com.example.ui.theme.GoldPlanButton
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.GoldTintDark
import com.example.ui.theme.GradientBlackTop
import com.example.ui.theme.GradientCharcoalMid
import com.example.ui.theme.GradientGrayBottom
import com.example.ui.theme.GreenPlanBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateInk
import com.example.util.WhatsAppLauncher
import com.example.viewmodel.BcvRateUiState
import com.example.viewmodel.BcvRateViewModel
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun SubscriptionMenuScreen(
    onOpenControlPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bcvRateViewModel: BcvRateViewModel = viewModel(
        factory = viewModelFactory {
            initializer { BcvRateViewModel() }
        }
    )
    val bcvRateState by bcvRateViewModel.rateState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val keyboardController = LocalSoftwareKeyboardController.current

    var selectedCycle by rememberSaveable { mutableStateOf(BillingCycle.TRIMESTRAL) }
    var projectPrompt by rememberSaveable { mutableStateOf("") }

    val whatsappErrorMsg = stringResource(R.string.whatsapp_not_found)
    val emptyPromptMsg = stringResource(R.string.empty_project_prompt)

    fun sendCustomProjectToWhatsApp() {
        val trimmed = projectPrompt.trim()
        if (trimmed.isEmpty()) {
            scope.launch { snackbarHostState.showSnackbar(emptyPromptMsg) }
            return
        }
        keyboardController?.hide()
        val message = WhatsAppLauncher.buildCustomProjectMessage(trimmed, selectedCycle)
        val launched = WhatsAppLauncher.openWhatsApp(context, message)
        if (!launched) {
            scope.launch { snackbarHostState.showSnackbar(whatsappErrorMsg) }
        }
    }

    val backgroundBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                GradientBlackTop,
                GradientCharcoalMid,
                GradientGrayBottom
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentColor = DarkTextPrimary,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                StickyPlansHeader(
                    onOpenControlPanel = onOpenControlPanel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                )
            },
            bottomBar = {
                ProjectBriefBottomBar(
                    value = projectPrompt,
                    onValueChange = { projectPrompt = it },
                    onSendClick = { sendCustomProjectToWhatsApp() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                )
            }
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                val isCompactPhone = maxWidth < 400.dp
                val horizontalPadding = if (isCompactPhone) 16.dp else 22.dp
                val cardPadding = if (isCompactPhone) 18.dp else 22.dp
                val listSpacing = if (isCompactPhone) 14.dp else 18.dp

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp),
                    contentPadding = PaddingValues(
                        horizontal = horizontalPadding,
                        vertical = 12.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(listSpacing)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = stringResource(R.string.hero_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = DarkTextSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            BillingCycleSelector(
                                selectedCycle = selectedCycle,
                                onSelectCycle = { selectedCycle = it }
                            )
                            PaymentTrustStrip()
                        }
                    }

                    items(
                        items = PlanCatalog.plans,
                        key = { it.tier.apiValue }
                    ) { plan ->
                        SubscriptionPlanCard(
                            plan = plan,
                            selectedCycle = selectedCycle,
                            bcvRateState = bcvRateState,
                            cardPadding = cardPadding,
                            onSelectPlanClick = {
                                val message = WhatsAppLauncher.buildPlanMessage(plan, selectedCycle)
                                val launched = WhatsAppLauncher.openWhatsApp(context, message)
                                if (!launched) {
                                    scope.launch { snackbarHostState.showSnackbar(whatsappErrorMsg) }
                                }
                            }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun StickyPlansHeader(
    onOpenControlPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.hero_title),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 23.sp
                        ),
                        color = DarkTextPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 48.dp)
                    )
                    IconButton(
                        onClick = onOpenControlPanel,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .minimumInteractiveComponentSize()
                            .testTag("open_panel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DashboardCustomize,
                            contentDescription = stringResource(R.string.open_control_panel_cd),
                            tint = DarkTextSecondary
                        )
                    }
                }
                HorizontalDivider(color = GlassBorderSubtle.copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
private fun BillingCycleSelector(
    selectedCycle: BillingCycle,
    onSelectCycle: (BillingCycle) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = GlassPillTrack,
        border = BorderStroke(1.dp, GlassBorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            BillingCycle.entries.forEach { cycle ->
                val selected = cycle == selectedCycle
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) GlassPillSelected else Color.Transparent,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectCycle(cycle) }
                        .testTag("cycle_option_${cycle.apiValue.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = cycle.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) DarkTextPrimary else DarkTextSecondary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (cycle.discountLabel != null) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(EmeraldSoft)
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = cycle.discountLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        lineHeight = 11.sp
                                    ),
                                    color = EmeraldTintDark,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentTrustStrip() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Lock,
            contentDescription = null,
            tint = EmeraldAccent,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = stringResource(R.string.payment_trust_label),
            style = MaterialTheme.typography.bodySmall,
            color = DarkTextSecondary
        )
    }
}

@Composable
private fun SubscriptionPlanCard(
    plan: SubscriptionPlan,
    selectedCycle: BillingCycle,
    bcvRateState: BcvRateUiState,
    cardPadding: Dp,
    onSelectPlanClick: () -> Unit
) {
    val isPopular = plan.isHighlighted
    val borderColor = when (plan.tier) {
        PlanTier.BASICO -> BluePlanBorder
        PlanTier.ESTANDAR -> GreenPlanBorder
        PlanTier.AVANZADO -> GoldPlanBorder
    }
    val itemMarkerTint = when (plan.tier) {
        PlanTier.BASICO -> BluePlanBorder
        PlanTier.ESTANDAR -> EmeraldAccent
        PlanTier.AVANZADO -> GoldPlanBorder
    }
    val buttonContainerColor = when (plan.tier) {
        PlanTier.BASICO -> BluePlanButton
        PlanTier.ESTANDAR -> EmeraldDeep
        PlanTier.AVANZADO -> GoldPlanButton
    }
    val buttonContentColor = when (plan.tier) {
        PlanTier.BASICO -> PureWhite
        PlanTier.ESTANDAR -> PureWhite
        PlanTier.AVANZADO -> SlateInk
    }
    val buttonTestTag = when (plan.tier) {
        PlanTier.BASICO -> "plan_cta_basico"
        PlanTier.ESTANDAR -> "plan_cta_estandar"
        PlanTier.AVANZADO -> "plan_cta_avanzado"
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent,
            contentColor = DarkTextPrimary
        ),
        border = BorderStroke(1.5.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(cardPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = plan.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = DarkTextPrimary,
                    modifier = Modifier.weight(1f)
                )

                if (plan.badge != null) {
                    val badgeContainer = if (isPopular) EmeraldSoft else GoldSoft
                    val badgeContent = if (isPopular) EmeraldTintDark else GoldTintDark
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = badgeContainer
                    ) {
                        Text(
                            text = plan.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeContent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            val vesFormatter = remember {
                DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.forLanguageTag("es-VE")))
            }
            val vesReferenceText = when (bcvRateState) {
                is BcvRateUiState.Available -> {
                    val vesAmount = plan.usdAmountFor(selectedCycle) * bcvRateState.vesPerUsd
                    stringResource(R.string.bcv_bs_reference, vesFormatter.format(vesAmount))
                }
                BcvRateUiState.Loading -> stringResource(R.string.bcv_bs_loading)
                BcvRateUiState.Unavailable -> stringResource(R.string.bcv_bs_unavailable)
            }

            AnimatedContent(
                targetState = Triple(
                    plan.priceFor(selectedCycle),
                    selectedCycle.suffix,
                    vesReferenceText
                ),
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "plan_price_transition"
            ) { (price, suffix, bsReference) ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = price,
                            style = MaterialTheme.typography.displaySmall,
                            color = DarkTextPrimary
                        )
                        Text(
                            text = suffix,
                            style = MaterialTheme.typography.bodyMedium,
                            color = DarkTextSecondary,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                    Text(
                        text = bsReference,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = DarkTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Text(
                text = plan.tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = DarkTextSecondary
            )

            HorizontalDivider(color = borderColor.copy(alpha = 0.35f))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                plan.highlights.forEach { point ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = itemMarkerTint,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(17.dp)
                        )
                        Text(
                            text = point,
                            style = MaterialTheme.typography.bodyMedium,
                            color = DarkTextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = onSelectPlanClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonContainerColor,
                    contentColor = buttonContentColor
                ),
                contentPadding = PaddingValues(vertical = 14.dp, horizontal = 18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag(buttonTestTag)
            ) {
                Text(
                    text = plan.ctaLabel,
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun ProjectBriefBottomBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSendClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column {
            HorizontalDivider(color = GlassBorderSubtle)
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = value,
                        onValueChange = onValueChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.project_prompt_placeholder),
                                style = MaterialTheme.typography.bodySmall,
                                color = DarkTextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        maxLines = 3,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DarkTextPrimary,
                            unfocusedTextColor = DarkTextPrimary,
                            cursorColor = EmeraldAccent,
                            focusedContainerColor = GlassInputFill,
                            unfocusedContainerColor = GlassInputFill,
                            focusedBorderColor = EmeraldAccent,
                            unfocusedBorderColor = GlassBorderSubtle
                        ),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Send
                        ),
                        keyboardActions = KeyboardActions(onSend = { onSendClick() }),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("project_brief_input")
                    )

                    Surface(
                        shape = CircleShape,
                        color = EmeraldDeep,
                        contentColor = PureWhite,
                        modifier = Modifier
                            .size(48.dp)
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(onClick = onSendClick)
                            .testTag("send_project_whatsapp_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = stringResource(R.string.send_whatsapp_cd),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.developer_footer),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    letterSpacing = 0.3.sp
                ),
                color = FooterYellow,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}
