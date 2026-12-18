/*
 * Copyright (C) 2026 The Lawnchair Authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.android.launcher3;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Intent;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.android.launcher3.folder.FolderIcon;
import com.android.launcher3.model.ModelWriter;
import com.android.launcher3.model.data.FolderInfo;
import com.android.launcher3.model.data.WorkspaceItemInfo;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import app.lawnchair.folder.FolderCoverMode;

/** Regression tests for the two sources of a folder cover. */
@RunWith(AndroidJUnit4.class)
public class FolderCoverModeTest {
    private final FolderCoverMode mMode = FolderCoverMode.INSTANCE;
    private final ModelWriter mWriter = mock(ModelWriter.class);

    @Test
    public void ordinaryFolder_tracksFirstPreviewItemOnlyWhileEnabled() {
        FolderIcon icon = mock(FolderIcon.class);
        icon.mInfo = new FolderInfo();
        WorkspaceItemInfo first = new WorkspaceItemInfo();
        WorkspaceItemInfo second = new WorkspaceItemInfo();
        when(icon.getPreviewItemsOnPage(0)).thenReturn(List.of(first, second));
        assertNull(mMode.getCoverItem(icon));

        mMode.toggle(icon.mInfo, mWriter);
        assertSame(first, mMode.getCoverItem(icon));
        when(icon.getPreviewItemsOnPage(0)).thenReturn(List.of(second, first));
        assertSame(second, mMode.getCoverItem(icon));
        when(icon.getPreviewItemsOnPage(0)).thenReturn(List.of());
        assertNull(mMode.getCoverItem(icon));

        mMode.toggle(icon.mInfo, mWriter);
        assertFalse(mMode.isEnabled(icon.mInfo));
        verify(mWriter, times(2)).updateItemInDatabase(icon.mInfo);
    }

    @Test
    public void importedFolder_disableCopyAndReenablePreserveIndependentTarget() {
        FolderIcon icon = mock(FolderIcon.class);
        FolderInfo info = new FolderInfo();
        icon.mInfo = info;
        info.options = FolderInfo.FLAG_APP_COVER | FolderInfo.FLAG_MANUAL_FOLDER_NAME;
        info.coverIntent = new Intent(Intent.ACTION_MAIN)
                .putExtra(FolderInfo.EXTRA_COVER_LABEL, "Timer");
        info.coverIcon = new byte[]{1, 2, 3};
        when(icon.getPreviewItemsOnPage(0)).thenReturn(List.of(new WorkspaceItemInfo()));

        assertTrue(mMode.isEnabled(info));
        assertNull(mMode.getCoverItem(icon));
        mMode.toggle(info, mWriter);
        assertFalse(mMode.isEnabled(info));
        assertTrue(info.hasOption(FolderInfo.FLAG_APP_COVER));
        assertTrue(info.hasOption(FolderInfo.FLAG_MANUAL_FOLDER_NAME));

        FolderInfo copy = (FolderInfo) info.makeShallowCopy();
        assertFalse(mMode.isEnabled(copy));
        mMode.toggle(copy, mWriter);
        assertTrue(mMode.isEnabled(copy));
        assertTrue(copy.hasOption(FolderInfo.FLAG_APP_COVER));
        assertFalse(copy.hasOption(FolderInfo.FLAG_COVER_MODE));
        assertSame(info.coverIntent, copy.coverIntent);
        assertSame(info.coverIcon, copy.coverIcon);
        verify(mWriter).updateItemInDatabase(info);
        verify(mWriter).updateItemInDatabase(copy);
    }
}
