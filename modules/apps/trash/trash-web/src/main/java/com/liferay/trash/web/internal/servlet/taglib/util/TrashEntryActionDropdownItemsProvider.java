/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.trash.web.internal.servlet.taglib.util;

import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItem;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItemListBuilder;
import com.liferay.petra.function.UnsafeConsumer;
import com.liferay.portal.kernel.change.tracking.CTCollectionThreadLocal;
import com.liferay.portal.kernel.language.LanguageUtil;
import com.liferay.portal.kernel.portlet.LiferayPortletRequest;
import com.liferay.portal.kernel.portlet.LiferayPortletResponse;
import com.liferay.portal.kernel.portlet.LiferayWindowState;
import com.liferay.portal.kernel.portlet.url.builder.PortletURLBuilder;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.trash.TrashHandler;
import com.liferay.portal.kernel.trash.TrashHandlerRegistryUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.trash.model.TrashEntry;

import java.util.List;

/**
 * @author Eudaldo Alonso
 */
public class TrashEntryActionDropdownItemsProvider {

	public TrashEntryActionDropdownItemsProvider(
		LiferayPortletRequest liferayPortletRequest,
		LiferayPortletResponse liferayPortletResponse, TrashEntry trashEntry) {

		_liferayPortletResponse = liferayPortletResponse;
		_trashEntry = trashEntry;

		_themeDisplay = (ThemeDisplay)liferayPortletRequest.getAttribute(
			WebKeys.THEME_DISPLAY);

		_trashHandler = TrashHandlerRegistryUtil.getTrashHandler(
			trashEntry.getClassName());
	}

	public List<DropdownItem> getActionDropdownItems() throws Exception {
		return DropdownItemListBuilder.addGroup(
			dropdownGroupItem -> {
				boolean restorable = _trashHandler.isRestorable(
					_trashEntry.getClassPK());

				dropdownGroupItem.setDropdownItems(
					DropdownItemListBuilder.add(
						() -> restorable, _getRestoreActionUnsafeConsumer()
					).add(
						() ->
							!restorable &&
							_trashHandler.isMovable(_trashEntry.getClassPK()),
						_getMoveActionUnsafeConsumer()
					).build());

				dropdownGroupItem.setSeparator(true);
			}
		).addGroup(
			dropdownGroupItem -> {
				dropdownGroupItem.setDropdownItems(
					DropdownItemListBuilder.add(
						() ->
							CTCollectionThreadLocal.isProductionMode() &&
							_trashHandler.isDeletable(_trashEntry.getClassPK()),
						_getDeleteActionUnsafeConsumer()
					).build());
				dropdownGroupItem.setSeparator(true);
			}
		).build();
	}

	private UnsafeConsumer<DropdownItem, Exception>
		_getDeleteActionUnsafeConsumer() {

		return dropdownItem -> {
			dropdownItem.putData("action", "deleteEntry");
			dropdownItem.putData(
				"deleteEntryURL",
				PortletURLBuilder.createActionURL(
					_liferayPortletResponse
				).setActionName(
					"deleteEntries"
				).setRedirect(
					_themeDisplay.getURLCurrent()
				).setParameter(
					"trashEntryId", _trashEntry.getEntryId()
				).buildString());
			dropdownItem.setIcon("trash");
			dropdownItem.setLabel(
				LanguageUtil.get(_themeDisplay.getLocale(), "delete"));
		};
	}

	private UnsafeConsumer<DropdownItem, Exception>
		_getMoveActionUnsafeConsumer() {

		return dropdownItem -> {
			dropdownItem.putData("action", "moveEntry");
			dropdownItem.putData(
				"moveEntryURL",
				PortletURLBuilder.createRenderURL(
					_liferayPortletResponse
				).setMVCPath(
					"/view_container_model.jsp"
				).setParameter(
					"classNameId", _trashEntry.getClassNameId()
				).setParameter(
					"classPK", _trashEntry.getClassPK()
				).setParameter(
					"containerModelClassNameId",
					PortalUtil.getClassNameId(
						_trashHandler.getContainerModelClassName(
							_trashEntry.getClassPK()))
				).setWindowState(
					LiferayWindowState.POP_UP
				).buildString());
			dropdownItem.setIcon("restore");
			dropdownItem.setLabel(
				LanguageUtil.get(_themeDisplay.getLocale(), "restore"));
		};
	}

	private UnsafeConsumer<DropdownItem, Exception>
		_getRestoreActionUnsafeConsumer() {

		return dropdownItem -> {
			dropdownItem.putData("action", "restoreEntry");
			dropdownItem.putData(
				"restoreEntryURL",
				PortletURLBuilder.createActionURL(
					_liferayPortletResponse
				).setActionName(
					"restoreEntries"
				).setRedirect(
					_themeDisplay.getURLCurrent()
				).setParameter(
					"trashEntryId", _trashEntry.getEntryId()
				).buildString());
			dropdownItem.setIcon("restore");
			dropdownItem.setLabel(
				LanguageUtil.get(_themeDisplay.getLocale(), "restore"));
		};
	}

	private final LiferayPortletResponse _liferayPortletResponse;
	private final ThemeDisplay _themeDisplay;
	private final TrashEntry _trashEntry;
	private final TrashHandler _trashHandler;

}