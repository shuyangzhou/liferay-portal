/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.segments.internal.model.listener;

import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.exception.ModelListenerException;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.ModelListener;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.UserGroupRole;
import com.liferay.portal.kernel.service.ClassNameLocalService;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.segments.criteria.Criteria;
import com.liferay.segments.internal.cache.SegmentsEntryCacheUtil;
import com.liferay.segments.model.SegmentsEntry;
import com.liferay.segments.model.SegmentsEntryRel;
import com.liferay.segments.provider.SegmentsEntryProvider;
import com.liferay.segments.provider.SegmentsEntryProviderRegistry;
import com.liferay.segments.service.SegmentsEntryLocalService;
import com.liferay.segments.service.SegmentsEntryRelLocalService;

import java.util.List;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Laszlo Pap
 */
@Component(service = ModelListener.class)
public class UserGroupRoleModelListener
	extends BaseModelListener<UserGroupRole> {

	@Override
	public void onAfterCreate(UserGroupRole userGroupRole)
		throws ModelListenerException {

		SegmentsEntryCacheUtil.clear(userGroupRole.getUserId());
	}

	@Override
	public void onAfterRemove(UserGroupRole userGroupRole)
		throws ModelListenerException {

		SegmentsEntryCacheUtil.clear(userGroupRole.getUserId());

		try {
			List<SegmentsEntryRel> segmentsEntryRels =
				_segmentsEntryRelLocalService.getSegmentsEntryRels(
					_classNameLocalService.getClassNameId(User.class),
					userGroupRole.getUserId());

			long[] segmentsEntryIds = TransformUtil.transformToLongArray(
				segmentsEntryRels, SegmentsEntryRel::getSegmentsEntryId);

			for (SegmentsEntryRel segmentsEntryRel : segmentsEntryRels) {
				if (_isRetained(
						segmentsEntryIds, segmentsEntryRel, userGroupRole)) {

					continue;
				}

				_segmentsEntryRelLocalService.deleteSegmentsEntryRel(
					segmentsEntryRel);
			}
		}
		catch (Exception exception) {
			throw new ModelListenerException(exception);
		}
	}

	private boolean _isRetained(
			long[] segmentsEntryIds, SegmentsEntryRel segmentsEntryRel,
			UserGroupRole userGroupRole)
		throws Exception {

		SegmentsEntry segmentsEntry =
			_segmentsEntryLocalService.fetchSegmentsEntry(
				segmentsEntryRel.getSegmentsEntryId());

		if ((segmentsEntry == null) ||
			(segmentsEntry.getCriteriaObj() == null)) {

			return true;
		}

		Criteria criteria = segmentsEntry.getCriteriaObj();

		String filterString = GetterUtil.getString(
			criteria.getFilterString(Criteria.Type.MODEL));

		if (!filterString.contains("userGroupRoleIds") ||
			!filterString.contains(String.valueOf(userGroupRole.getRoleId()))) {

			return true;
		}

		SegmentsEntryProvider segmentsEntryProvider =
			_segmentsEntryProviderRegistry.getSegmentsEntryProvider(
				segmentsEntry.getSource());

		if (segmentsEntryProvider == null) {
			return true;
		}

		return ArrayUtil.isNotEmpty(
			segmentsEntryProvider.getSegmentsEntryIds(
				segmentsEntry.getGroupId(), User.class.getName(),
				userGroupRole.getUserId(), null,
				new long[] {segmentsEntry.getSegmentsEntryId()},
				segmentsEntryIds));
	}

	@Reference
	private ClassNameLocalService _classNameLocalService;

	@Reference
	private SegmentsEntryLocalService _segmentsEntryLocalService;

	@Reference
	private SegmentsEntryProviderRegistry _segmentsEntryProviderRegistry;

	@Reference
	private SegmentsEntryRelLocalService _segmentsEntryRelLocalService;

}