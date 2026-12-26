/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.frontend.model;

/**
 * @author Marco Leo
 * @author Alessio Antonio Rendina
 */
public class HeaderActionModel {

	public HeaderActionModel(
		String additionalClasses, String href, String id, String label) {

		this(additionalClasses, null, href, id, label, null);
	}

	public HeaderActionModel(
		String additionalClasses, String formId, String href, String id,
		String label) {

		this(additionalClasses, formId, href, id, label, null);
	}

	public HeaderActionModel(
		String additionalClasses, String formId, String href, String id,
		String label, String submitButtonId) {

		_additionalClasses = additionalClasses;
		_formId = formId;
		_href = href;
		_id = id;
		_label = label;
		_submitButtonId = submitButtonId;
	}

	public String getAdditionalClasses() {
		return _additionalClasses;
	}

	public String getFormId() {
		return _formId;
	}

	public String getHref() {
		return _href;
	}

	public String getId() {
		return _id;
	}

	public String getLabel() {
		return _label;
	}

	public String getSubmitButtonId() {
		return _submitButtonId;
	}

	public void setAdditionalClasses(String additionalClasses) {
		_additionalClasses = additionalClasses;
	}

	private String _additionalClasses;
	private final String _formId;
	private final String _href;
	private final String _id;
	private final String _label;
	private final String _submitButtonId;

}