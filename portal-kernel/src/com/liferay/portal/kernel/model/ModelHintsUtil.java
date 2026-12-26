/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.model;

import com.liferay.portal.kernel.util.Tuple;

import java.io.InputStream;

import java.util.List;
import java.util.Map;

/**
 * @author Brian Wing Shun Chan
 */
public class ModelHintsUtil {

	public static Map<String, String> getHints(String model, String field) {
		return _modelHints.getHints(model, field);
	}

	public static int getMaxLength(String model, String field) {
		return _modelHints.getMaxLength(model, field);
	}

	public static ModelHints getModelHints() {
		return _modelHints;
	}

	public static List<String> getModels() {
		return _modelHints.getModels();
	}

	public static String getType(String model, String field) {
		return _modelHints.getType(model, field);
	}

	public static List<Tuple> getValidators(String model, String field) {
		return _modelHints.getValidators(model, field);
	}

	public static boolean hasField(String model, String field) {
		return _modelHints.hasField(model, field);
	}

	public static boolean isCustomValidator(String validatorName) {
		return _modelHints.isCustomValidator(validatorName);
	}

	public static boolean isLocalized(String model, String field) {
		return _modelHints.isLocalized(model, field);
	}

	public static void read(ClassLoader classLoader, InputStream inputStream)
		throws Exception {

		_modelHints.read(classLoader, inputStream);
	}

	public static String trimString(String model, String field, String value) {
		return _modelHints.trimString(model, field, value);
	}

	public void setModelHints(ModelHints modelHints) {
		_modelHints = modelHints;
	}

	private static ModelHints _modelHints;

}