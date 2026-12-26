/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.cms.site.initializer.internal.bulk.selection;

import com.liferay.bulk.selection.BulkSelectionAction;
import com.liferay.object.model.ObjectEntry;
import com.liferay.object.model.ObjectEntryFolder;
import com.liferay.portal.kernel.model.User;

import java.io.Serializable;

import java.util.Map;

import org.osgi.service.component.annotations.Component;

/**
 * @author Jürgen Kappler
 */
@Component(
	property = "bulk.selection.action.key=duplicate.object",
	service = BulkSelectionAction.class
)
public class DuplicateBulkSelectionAction extends CopyBulkSelectionAction {

	@Override
	protected void doExecute(
			User user, Map<String, Serializable> inputMap, Object object)
		throws Exception {

		if (object instanceof ObjectEntry objectEntry) {
			doExecute(
				objectEntry.getGroupId(), objectEntry,
				objectEntry.getObjectEntryFolderId(), user);
		}
		else if (object instanceof ObjectEntryFolder objectEntryFolder) {
			doExecute(
				objectEntryFolder.getGroupId(), objectEntryFolder,
				objectEntryFolder.getParentObjectEntryFolderId(), user);
		}
		else {
			throw new IllegalArgumentException("Unsupported object " + object);
		}
	}

}