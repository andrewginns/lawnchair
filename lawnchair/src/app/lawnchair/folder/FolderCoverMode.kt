package app.lawnchair.folder

import android.view.View
import com.android.launcher3.Launcher
import com.android.launcher3.folder.FolderIcon
import com.android.launcher3.model.ModelWriter
import com.android.launcher3.model.data.FolderInfo
import com.android.launcher3.model.data.WorkspaceItemInfo
import com.android.launcher3.touch.ItemClickHandler

/**
 * A native cover follows the first preview item. An imported Nova cover keeps its independent
 * launch target, artwork and label even when the user switches back to a folder preview.
 */
object FolderCoverMode {

    fun isEnabled(info: FolderInfo): Boolean = if (info.coverIntent != null) {
        !info.hasOption(FolderInfo.FLAG_APP_COVER_DISABLED)
    } else {
        info.hasOption(FolderInfo.FLAG_COVER_MODE)
    }

    fun toggle(info: FolderInfo, writer: ModelWriter) {
        val flag = if (info.coverIntent != null) FolderInfo.FLAG_APP_COVER_DISABLED else FolderInfo.FLAG_COVER_MODE
        info.setOption(flag, !info.hasOption(flag), writer)
    }

    /**
     * The app cover mode should represent, i.e. the first item in the folder's current preview
     * order. Returns null when cover mode is off, the folder is empty, or its first item can't
     * stand in for a single app (e.g. an app pair) -- callers should fall back to the folder's
     * normal behavior in that case. This is always read live from the folder's contents, so an
     * uninstalled cover app or a reordered folder is picked up automatically the next time it's
     * checked, with no extra state to keep in sync.
     */
    fun getCoverItem(folderIcon: FolderIcon): WorkspaceItemInfo? {
        if (folderIcon.mInfo.coverIntent != null || !isEnabled(folderIcon.mInfo)) return null
        return folderIcon.getPreviewItemsOnPage(0).firstOrNull() as? WorkspaceItemInfo
    }

    /**
     * Launches the folder's cover app in place of opening the folder.
     * @return false when cover mode isn't applicable, so the caller should open the folder as
     * usual.
     */
    fun launchCoverApp(view: View, folderIcon: FolderIcon): Boolean {
        if (!folderIcon.canSwipeOpenCover()) return false
        val launcher = Launcher.getLauncher(view.context)
        if (folderIcon.mInfo.coverIntent != null) return folderIcon.launchImportedCover(launcher)
        val item = getCoverItem(folderIcon) ?: return false
        ItemClickHandler.onClickAppShortcut(view, item, launcher)
        return true
    }
}
