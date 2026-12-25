/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.internal.model.adapter;

import com.liferay.exportimport.kernel.lar.StagedModelType;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.GroupWrapper;
import com.liferay.site.model.adapter.StagedGroup;

import java.io.Serializable;

import java.util.Date;
import java.util.Map;
import java.util.Objects;

/**
 * @author Daniel Kocsis
 */
public class StagedGroupImpl extends GroupWrapper implements StagedGroup {

	public StagedGroupImpl(Group group) {
		super(group);

		Objects.requireNonNull(
			group, "Unable to create a new staged group for a null group");

		_group = group;
	}

	@Override
	public Object clone() {
		return new StagedGroupImpl((Group)_group.clone());
	}

	@Override
	public Date getCreateDate() {
		return new Date();
	}

	@Override
	public Group getGroup() {
		return _group;
	}

	@Override
	public boolean getInheritContent() {
		return _group.isInheritContent();
	}

	@Override
	public boolean getManualMembership() {
		return _group.isManualMembership();
	}

	@Override
	public Map<String, Object> getModelAttributes() {
		return _group.getModelAttributes();
	}

	@Override
	public Class<?> getModelClass() {
		return StagedGroup.class;
	}

	@Override
	public String getModelClassName() {
		return StagedGroup.class.getName();
	}

	@Override
	public Date getModifiedDate() {
		return new Date();
	}

	@Override
	public boolean getSite() {
		return _group.isSite();
	}

	@Override
	public StagedModelType getStagedModelType() {
		return new StagedModelType(StagedGroup.class);
	}

	@Override
	public void setCompanyId(long companyId) {
		throw new UnsupportedOperationException();
	}

	@Override
	public void setCreateDate(Date createDate) {
		throw new UnsupportedOperationException();
	}

	@Override
	public void setModelAttributes(Map<String, Object> attributes) {
		_group.setModelAttributes(attributes);
	}

	@Override
	public void setModifiedDate(Date modifiedDate) {
		throw new UnsupportedOperationException();
	}

	@Override
	public void setPrimaryKeyObj(Serializable primaryKeyObj) {
		throw new UnsupportedOperationException();
	}

	@Override
	public void setUuid(String uuid) {
		throw new UnsupportedOperationException();
	}

	@Override
	public Group toEscapedModel() {
		return _group.toEscapedModel();
	}

	@Override
	public Group toUnescapedModel() {
		return _group.toUnescapedModel();
	}

	private final Group _group;

}