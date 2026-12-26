/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.order.rule.internal.model.listener;

import com.liferay.commerce.model.CommerceOrderType;
import com.liferay.commerce.order.rule.model.COREntryRel;
import com.liferay.commerce.order.rule.model.COREntryRelTable;
import com.liferay.commerce.order.rule.service.COREntryRelLocalService;
import com.liferay.petra.sql.dsl.DSLQueryFactoryUtil;
import com.liferay.portal.kernel.exception.ModelListenerException;
import com.liferay.portal.kernel.exception.PortalException;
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
public class CommerceOrderTypeModelListener
	extends BaseModelListener<CommerceOrderType> {

	@Override
	public void onBeforeRemove(CommerceOrderType commerceOrderType)
		throws ModelListenerException {

		List<COREntryRel> corEntryRels = _corEntryRelLocalService.dslQuery(
			DSLQueryFactoryUtil.select(
				COREntryRelTable.INSTANCE
			).from(
				COREntryRelTable.INSTANCE
			).where(
				COREntryRelTable.INSTANCE.classNameId.eq(
					_classNameLocalService.getClassNameId(
						CommerceOrderType.class)
				).and(
					COREntryRelTable.INSTANCE.classPK.eq(
						commerceOrderType.getCommerceOrderTypeId())
				)
			));

		try {
			for (COREntryRel corEntryRel : corEntryRels) {
				_corEntryRelLocalService.deleteCOREntryRel(corEntryRel);
			}
		}
		catch (PortalException portalException) {
			throw new ModelListenerException(portalException);
		}
	}

	@Reference
	private ClassNameLocalService _classNameLocalService;

	@Reference
	private COREntryRelLocalService _corEntryRelLocalService;

}