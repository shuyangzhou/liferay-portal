/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.change.tracking.internal.spi.listener;

import com.liferay.change.tracking.internal.CTServiceRegistry;
import com.liferay.change.tracking.model.CTEntry;
import com.liferay.change.tracking.service.CTEntryLocalService;
import com.liferay.change.tracking.spi.listener.CTEventListener;
import com.liferay.dynamic.data.mapping.model.DDMFieldAttribute;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.service.change.tracking.CTService;
import com.liferay.portal.kernel.util.Portal;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Brooke Dalton
 */
@Component(service = CTEventListener.class)
public class DDMFieldAttributeCTEventListener implements CTEventListener {

	@Override
	public void onAfterPublish(long ctCollectionId) {
		List<CTEntry> ctEntries = _ctEntryLocalService.getCTEntries(
			ctCollectionId,
			_portal.getClassNameId(DDMFieldAttribute.class.getName()));

		if (ctEntries.isEmpty()) {
			return;
		}

		CTService<DDMFieldAttribute> ctService =
			(CTService<DDMFieldAttribute>)_ctServiceRegistry.getCTService(
				_portal.getClassNameId(DDMFieldAttribute.class.getName()));

		Pattern pattern = Pattern.compile(
			"(\\?|&(?:amp;)?)previewCTCollectionId=" + ctCollectionId +
				"(?!\\d)(&(?:amp;)?)?");

		ctService.updateWithUnsafeFunction(
			ddmFieldAttributeCTPersistence -> {
				for (CTEntry ctEntry : ctEntries) {
					DDMFieldAttribute ddmFieldAttribute =
						ddmFieldAttributeCTPersistence.fetchByPrimaryKey(
							ctEntry.getModelClassPK());

					if (ddmFieldAttribute == null) {
						continue;
					}

					Matcher matcher = pattern.matcher(
						ddmFieldAttribute.getAttributeValue());

					if (!matcher.find()) {
						continue;
					}

					ddmFieldAttribute.setAttributeValue(
						matcher.replaceAll(
							matchResult -> {
								if (matchResult.group(2) == null) {
									return StringPool.BLANK;
								}

								return matchResult.group(1);
							}));

					ddmFieldAttributeCTPersistence.update(ddmFieldAttribute);
				}

				return null;
			});
	}

	@Reference
	private CTEntryLocalService _ctEntryLocalService;

	@Reference
	private CTServiceRegistry _ctServiceRegistry;

	@Reference
	private Portal _portal;

}