/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.shipping.engine.fixed.internal.model.listener;

import com.liferay.commerce.shipping.engine.fixed.model.CommerceShippingFixedOptionQualifier;
import com.liferay.commerce.shipping.engine.fixed.model.CommerceShippingFixedOptionQualifierTable;
import com.liferay.commerce.shipping.engine.fixed.service.CommerceShippingFixedOptionQualifierLocalService;
import com.liferay.commerce.term.model.CommerceTermEntry;
import com.liferay.petra.sql.dsl.DSLQueryFactoryUtil;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.ModelListener;
import com.liferay.portal.kernel.service.ClassNameLocalService;

import java.util.List;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
@Component(service = ModelListener.class)
public class CommerceTermEntryModelListener
	extends BaseModelListener<CommerceTermEntry> {

	@Override
	public void onBeforeRemove(CommerceTermEntry commerceTermEntry) {
		List<CommerceShippingFixedOptionQualifier>
			commerceShippingFixedOptionQualifiers =
				_commerceShippingFixedOptionQualifierLocalService.dslQuery(
					DSLQueryFactoryUtil.select(
						CommerceShippingFixedOptionQualifierTable.INSTANCE
					).from(
						CommerceShippingFixedOptionQualifierTable.INSTANCE
					).where(
						CommerceShippingFixedOptionQualifierTable.INSTANCE.
							classNameId.eq(
								_classNameLocalService.getClassNameId(
									CommerceTermEntry.class)
							).and(
								CommerceShippingFixedOptionQualifierTable.
									INSTANCE.classPK.eq(
										commerceTermEntry.
											getCommerceTermEntryId())
							)
					));

		for (CommerceShippingFixedOptionQualifier
				commerceShippingFixedOptionQualifier :
					commerceShippingFixedOptionQualifiers) {

			_commerceShippingFixedOptionQualifierLocalService.
				deleteCommerceShippingFixedOptionQualifier(
					commerceShippingFixedOptionQualifier);
		}
	}

	@Reference
	private ClassNameLocalService _classNameLocalService;

	@Reference
	private CommerceShippingFixedOptionQualifierLocalService
		_commerceShippingFixedOptionQualifierLocalService;

}