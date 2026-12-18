package com.example.data

import com.example.model.ComplicationProvider
import com.example.model.ComplicationSlotId
import com.example.model.WatchFaceUiState

object WffXmlGenerator {

    fun generateWatchFaceXml(state: WatchFaceUiState): String {
        val slot1 = state.slotAssignments[ComplicationSlotId.LOWER_LEFT_ARC] ?: ComplicationProvider.STEPS
        val slot2 = state.slotAssignments[ComplicationSlotId.LOWER_CENTER_ARC] ?: ComplicationProvider.BATTERY
        val slot3 = state.slotAssignments[ComplicationSlotId.RIGHT_FIELD] ?: ComplicationProvider.WEATHER
        val slot4 = state.slotAssignments[ComplicationSlotId.LOWER_LOBE] ?: ComplicationProvider.HEART_RATE
        val timePattern = if (state.use24Hour) "HH:mm" else "hh:mm"

        val activePalette = state.resolvedPalette
        val customResolved = state.customMix.toResolved()

        return buildString {
            appendLine("""<?xml version="1.0" encoding="utf-8"?>""")
            appendLine("""<!-- Wear OS 6 Watch Face Format v4 (ChronoPulse Yin-Yang · ${activePalette.displayName}) -->""")
            appendLine("""<WatchFace width="450" height="450">""")
            appendLine("""    <Metadata key="CLOCK_TYPE" value="${if (state.dialStyle.wffId == "digital") "DIGITAL" else "ANALOG"}" />""")
            appendLine("""    <Metadata key="PREVIEW_TIME" value="10:08:28" />""")
            appendLine("""    <Metadata key="STEP_GOAL" value="${state.telemetry.stepGoal}" />""")
            appendLine()
            appendLine("""    <UserConfigurations>""")
            appendLine("""        <ColorConfiguration id="theme_color" displayName="wff_theme_label" defaultValue="${activePalette.id}">""")
            com.example.model.WatchPalette.entries.forEach { preset ->
                appendLine("""            <ColorOption id="${preset.wffId}" displayName="wff_theme_${preset.wffId}" colors="${preset.yangHex} ${preset.yinHex} ${preset.accentHex}" />""")
            }
            appendLine("""            <ColorOption id="custom" displayName="wff_theme_custom" colors="${customResolved.yangHex} ${customResolved.yinHex} ${customResolved.accentHex}" />""")
            appendLine("""        </ColorConfiguration>""")
            appendLine("""        <ListConfiguration id="dial_style" displayName="wff_dial_style_label" defaultValue="${state.dialStyle.wffId}">""")
            appendLine("""            <ListOption id="hybrid" displayName="wff_dial_hybrid" />""")
            appendLine("""            <ListOption id="analog" displayName="wff_dial_analog" />""")
            appendLine("""            <ListOption id="digital" displayName="wff_dial_digital" />""")
            appendLine("""        </ListConfiguration>""")
            appendLine("""        <BooleanConfiguration id="show_seconds" displayName="wff_show_seconds_label" defaultValue="${if (state.showSeconds) "TRUE" else "FALSE"}" />""")
            appendLine("""        <BooleanConfiguration id="show_digital" displayName="wff_show_digital_label" defaultValue="${if (state.showDigital) "TRUE" else "FALSE"}" />""")
            appendLine("""    </UserConfigurations>""")
            appendLine()
            appendLine("""    <Scene backgroundColor="#FF000000">""")
            appendLine("""        <!-- Yin-Yang Split Dial (fades in Ambient Mode for <15% OPR) -->""")
            appendLine("""        <Group name="yinyang_dial_interactive" x="0" y="0" width="450" height="450">""")
            appendLine("""            <Variant mode="AMBIENT" target="alpha" value="0" />""")
            appendLine("""            <PartImage x="0" y="0" width="450" height="450">""")
            appendLine("""                <Image resource="wff_dial_yinyang" />""")
            appendLine("""            </PartImage>""")
            appendLine("""        </Group>""")
            appendLine()
            if (state.showDigital) {
                appendLine("""        <!-- Upper Ivory Lobe Digital Time & Date -->""")
                appendLine("""        <Group name="upper_digital_cluster" x="125" y="72" width="180" height="96">""")
                appendLine("""            <DigitalClock x="0" y="28" width="180" height="58">""")
                appendLine("""                <TimeText format="$timePattern" x="0" y="0" width="180" height="58" align="CENTER">""")
                appendLine("""                    <Font family="space_grotesk" size="46" color="#FF181A1F" />""")
                appendLine("""                </TimeText>""")
                appendLine("""            </DigitalClock>""")
                appendLine("""        </Group>""")
                appendLine()
            }
            appendLine(buildSlotXml(ComplicationSlotId.LOWER_LEFT_ARC, slot1))
            appendLine(buildSlotXml(ComplicationSlotId.LOWER_CENTER_ARC, slot2))
            appendLine(buildSlotXml(ComplicationSlotId.RIGHT_FIELD, slot3))
            appendLine(buildSlotXml(ComplicationSlotId.LOWER_LOBE, slot4))
            appendLine("""        <!-- Faceted Analog Clock Hands -->""")
            appendLine("""        <AnalogClock x="0" y="0" width="450" height="450">""")
            appendLine("""            <HourHand resource="wff_hour_hand" x="213" y="93" width="24" height="155" pivotX="0.5" pivotY="0.8516" />""")
            appendLine("""            <MinuteHand resource="wff_minute_hand" x="215" y="45" width="20" height="205" pivotX="0.5" pivotY="0.8780" />""")
            if (state.showSeconds) {
                appendLine("""            <SecondHand resource="wff_second_hand" x="220" y="30" width="10" height="245" pivotX="0.5" pivotY="0.7959">""")
                appendLine("""                <Variant mode="AMBIENT" target="alpha" value="0" />""")
                appendLine("""                <Sweep frequency="15" />""")
                appendLine("""            </SecondHand>""")
            }
            appendLine("""        </AnalogClock>""")
            appendLine("""    </Scene>""")
            appendLine("""</WatchFace>""")
        }
    }

    private fun buildSlotXml(slot: ComplicationSlotId, provider: ComplicationProvider): String {
        val comment = "<!-- Slot ${slot.wffSlotId}: ${slot.title} -> ${provider.displayName} -->"
        val supported = "SHORT_TEXT GOAL_PROGRESS RANGED_VALUE SMALL_IMAGE EMPTY"
        val defaultPolicy = if (provider == ComplicationProvider.WEATHER) {
            """            <DefaultProviderPolicy defaultSystemProvider="DAY_AND_DATE" defaultSystemProviderType="SHORT_TEXT" />
            <!-- Uses WFF v4 [WEATHER.IS_AVAILABLE] / [WEATHER.TEMPERATURE] expression -->"""
        } else {
            """            <DefaultProviderPolicy
                defaultSystemProvider="${provider.wffSystemProvider}"
                defaultSystemProviderType="${provider.wffDefaultType}" />"""
        }

        val (x, y, w, h) = when (slot) {
            ComplicationSlotId.LOWER_LEFT_ARC -> listOf(220, 42, 138, 168)
            ComplicationSlotId.LOWER_CENTER_ARC -> listOf(140, 225, 130, 145)
            ComplicationSlotId.RIGHT_FIELD -> listOf(266, 175, 110, 86)
            ComplicationSlotId.LOWER_LOBE -> listOf(198, 272, 104, 92)
        }
        val boundsTag = if (slot.isCurvedArc) {
            """            <BoundingBox x="0" y="0" width="$w" height="$h" />"""
        } else {
            """            <BoundingOval x="0" y="0" width="$w" height="$h" />"""
        }
        val fontColor = if (slot.isOnLightSurface) "#FF181A1F" else "#FFF0EDE5"
        val arcAttrs = if (slot == ComplicationSlotId.LOWER_LEFT_ARC) {
            """centerX="32" centerY="74" width="186" height="186" startAngle="24" endAngle="146" direction="CLOCKWISE""""
        } else {
            """centerX="96" centerY="108" width="184" height="184" startAngle="206" endAngle="294" direction="CLOCKWISE""""
        }

        return buildString {
            appendLine("        $comment")
            appendLine("""        <ComplicationSlot slotId="${slot.wffSlotId}" x="$x" y="$y" width="$w" height="$h" supportedTypes="$supported">""")
            appendLine(boundsTag)
            appendLine(defaultPolicy)
            if (provider != ComplicationProvider.EMPTY) {
                appendLine("""            <Complication type="${provider.wffDefaultType}">""")
                if (provider == ComplicationProvider.WEATHER) {
                    appendLine("""                <Condition>""")
                    appendLine("""                    <Expressions><Expression name="weather_ok">[WEATHER.IS_AVAILABLE]</Expression></Expressions>""")
                    appendLine("""                    <Compare expression="weather_ok">""")
                    appendLine("""                        <PartText x="0" y="16" width="$w" height="44"><Text align="CENTER"><Font family="plus_jakarta_sans" size="24" color="$fontColor"><Template><![CDATA[%d°]]><Parameter expression="[WEATHER.TEMPERATURE]" /></Template></Font></Text></PartText>""")
                    appendLine("""                    </Compare>""")
                    appendLine("""                </Condition>""")
                } else if (slot.isCurvedArc) {
                    appendLine("""                <PartText x="0" y="0" width="$w" height="$h"><TextCircular $arcAttrs><Font family="plus_jakarta_sans" size="17" color="$fontColor"><Template><![CDATA[%s %s]]><Parameter expression="[COMPLICATION.TEXT]" /><Parameter expression="[COMPLICATION.TITLE]" /></Template></Font></TextCircular></PartText>""")
                } else {
                    appendLine("""                <PartText x="0" y="14" width="$w" height="58"><Text align="CENTER"><Font family="space_grotesk" size="26" color="$fontColor"><Template><![CDATA[%s %s]]><Parameter expression="[COMPLICATION.TEXT]" /><Parameter expression="[COMPLICATION.TITLE]" /></Template></Font></Text></PartText>""")
                }
                appendLine("""            </Complication>""")
            }
            appendLine("""        </ComplicationSlot>""")
        }
    }

    fun generateWatchFaceInfoXml(): String = """
<?xml version="1.0" encoding="utf-8"?>
<WatchFaceInfo>
    <Preview value="@drawable/preview_watchface" />
    <Category value="CATEGORY_EMPTY" />
    <AvailableInRetail value="true" />
    <MultipleInstancesAllowed value="true" />
    <Editable value="true" />
    <FlavorsSupported value="true" />
</WatchFaceInfo>
    """.trimIndent()

    fun generateWearManifestXml(): String = """
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-feature android:name="android.hardware.type.watch" />

    <!-- Standalone Wear OS 6 WFF v4 Bundle (minSdk 36 / Wear OS 6) -->
    <application
        android:hasCode="false"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name">

        <property
            android:name="com.google.wear.watchface.format.version"
            android:value="4" />

        <meta-data
            android:name="com.google.android.wearable.standalone"
            android:value="true" />
    </application>
</manifest>
    """.trimIndent()
}
