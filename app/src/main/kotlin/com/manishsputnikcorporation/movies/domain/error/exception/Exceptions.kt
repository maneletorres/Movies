package com.manishsputnikcorporation.movies.domain.error.exception

import java.lang.Exception

abstract class GenericException(message: String) : Exception(message)

class NetworkException(message: String) : GenericException(message)

class ServiceException(message: String) : GenericException(message)

class UnauthorizedException(message: String) : GenericException(message)
