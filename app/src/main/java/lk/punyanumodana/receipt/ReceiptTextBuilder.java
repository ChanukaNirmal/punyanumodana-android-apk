package lk.punyanumodana.receipt;

import android.text.TextUtils;

/** Builds the exact Punyānumodana wording used on the receipt. */
public final class ReceiptTextBuilder {

    private ReceiptTextBuilder() {
    }

    public static String build(String name, String donation, boolean female,
                               String manualParagraph) {
        String safeName = name == null ? "" : name.trim();
        String safeDonation = donation == null ? "" : donation.trim();
        String honorific = female ? "මහත්මියටත්" : "මහතාටත්";
        String possessive = female ? "එතුමියගේ" : "එතුමාගේ";

        StringBuilder text = new StringBuilder(1400);
        text.append("මෙම උතුම් පින්කම උදෙසා ")
                .append(safeDonation)
                .append(" කින් දායක වූ ")
                .append(safeName)
                .append(' ')
                .append(honorific)
                .append(", ")
                .append(possessive)
                .append(" පවුලේ සියලුම දෙනාටත් මෙම උතුම් කුසල කර්මයේ ආනිශංස අත්වේවා!")
                .append("\n\n")
                .append("මේ සාදුකාර දී අනුමෝදන් වන සියලු පින්කම්වල පුණ්‍යානුභාවයෙන් ")
                .append("සියලු දෙනාටම මෙලොව යහපතත්, පරලොව සුගතියත් උදා වේවා! ")
                .append("සියලු දුක් දොම්නස් දුරුවී, නිදුක් නිරෝගී සුවය, සිත් සැනසීම හා ")
                .append("සෞභාග්‍යය උදා වේවා!")
                .append("\n\n")
                .append("මේ උතුම් කුසලය නිවන් අවබෝධය පිණිසම හේතු වාසනා වේවා!")
                .append("\n\n")
                .append("සාධු! සාධු!! සාධු!!!");

        if (!TextUtils.isEmpty(manualParagraph) && !manualParagraph.trim().isEmpty()) {
            text.append("\n\n").append(manualParagraph.trim());
        }
        return text.toString();
    }
}
