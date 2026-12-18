/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.search.experiences.internal.blueprint.query;

import com.liferay.portal.kernel.json.JSONArray;
import com.liferay.portal.kernel.json.JSONException;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.search.query.QueriesUtil;
import com.liferay.portal.search.query.Query;
import com.liferay.search.experiences.internal.blueprint.property.PropertyValidator;

import java.nio.charset.StandardCharsets;

import java.util.Base64;
import java.util.Iterator;
import java.util.Objects;

/**
 * @author Petteri Karttunen
 */
public class QueryConverter {

	public Query toQuery(JSONObject jsonObject) {
		if (jsonObject == null) {
			return null;
		}

		Iterator<String> iterator = jsonObject.keys();

		if (!iterator.hasNext()) {
			return null;
		}

		String type = iterator.next();

		if (Objects.equals(type, "term")) {
			return _toTermQuery(jsonObject.getJSONObject(type));
		}

		_validate(jsonObject);

		return QueriesUtil.wrapper(
			PropertyValidator.validate(JSONUtil.toString(jsonObject)));
	}

	private Query _toTermQuery(JSONObject jsonObject1) {
		Iterator<String> iterator = jsonObject1.keys();

		String field = iterator.next();

		Object object = jsonObject1.get(field);

		if (object instanceof JSONObject) {
			JSONObject jsonObject2 = (JSONObject)object;

			Query query = QueriesUtil.term(
				field,
				PropertyValidator.validate(
					Objects.requireNonNull(
						jsonObject2.get("value"),
						"The key \"value\" is not set")));

			if (jsonObject2.get("boost") != null) {
				query.setBoost((float)jsonObject2.getDouble("boost"));
			}

			return query;
		}

		return QueriesUtil.term(field, PropertyValidator.validate(object));
	}

	private void _validate(Object object) {
		if (object instanceof JSONArray) {
			for (Object item : (JSONArray)object) {
				_validate(item);
			}

			return;
		}

		if (!(object instanceof JSONObject)) {
			return;
		}

		JSONObject jsonObject = (JSONObject)object;

		for (String key : jsonObject.keySet()) {
			if (Objects.equals(key, "_index") || Objects.equals(key, "index")) {
				throw new IllegalArgumentException(
					"The key \"" + key + "\" is not allowed");
			}

			Object value = jsonObject.get(key);

			if (Objects.equals(key, "wrapper") &&
				(value instanceof JSONObject)) {

				_validateWrapper((JSONObject)value);
			}

			_validate(value);
		}
	}

	private void _validateWrapper(JSONObject jsonObject) {
		Object query = jsonObject.get("query");

		if (!(query instanceof String)) {
			return;
		}

		Base64.Decoder decoder = Base64.getMimeDecoder();

		try {
			_validate(
				JSONFactoryUtil.createJSONObject(
					new String(
						decoder.decode((String)query),
						StandardCharsets.UTF_8)));
		}
		catch (JSONException jsonException) {
			throw new IllegalArgumentException(
				"Invalid \"wrapper\" query", jsonException);
		}
	}

}